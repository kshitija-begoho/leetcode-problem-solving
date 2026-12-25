package interviewpractice;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import interviewpractice.ExceptionPractice.BonusClient;
import interviewpractice.ExceptionPractice.InvalidAmountException;
import interviewpractice.ExceptionPractice.Unavailable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExceptionPracticeTest {

    private final ExceptionPractice p = new ExceptionPractice();

    // ---------- Level 1: basics ----------

    @Test
    void level1_parseOrDefaultFixesBadInput() {
        assertEquals(42, p.parseOrDefault("42", -1));
        assertEquals(7, p.parseOrDefault(" 7 ", -1));
        assertEquals(-1, p.parseOrDefault("12.x", -1));   // NumberFormatException caught -> fallback
    }

    @Test
    void level1_finallyAlwaysRuns() {
        assertEquals("try catch finally", p.traceOrder(true));
        assertEquals("try finally", p.traceOrder(false));
    }

    @Test
    void level1_checkedOrUncheckedComesFromTheFamilyTree() {
        assertTrue(p.isChecked(Exception.class));
        assertTrue(p.isChecked(IOException.class));
        assertTrue(p.isChecked(SQLException.class));
        assertTrue(p.isChecked(Unavailable.class));               // extends Exception
        assertFalse(p.isChecked(RuntimeException.class));
        assertFalse(p.isChecked(NumberFormatException.class));     // grandchild of RuntimeException
        assertFalse(p.isChecked(InvalidAmountException.class));    // extends RuntimeException
        assertFalse(p.isChecked(StackOverflowError.class));        // under Error
    }

    // ---------- Level 2: custom exceptions + wrapping ----------

    @Test
    void level2_customExceptionKeepsMessageAndCause() {
        Throwable cause = new NumberFormatException("x");
        InvalidAmountException e = new InvalidAmountException("bad amount: x", cause);
        assertEquals("bad amount: x", e.getMessage());
        assertSame(cause, e.getCause());
        assertEquals("only message", new InvalidAmountException("only message").getMessage());
    }

    @Test
    void level2_parseAmountWrapsTheRealCause() {
        assertEquals(new BigDecimal("12.50"), p.parseAmount(" 12.50 "));

        InvalidAmountException notANumber = assertThrows(InvalidAmountException.class, () -> p.parseAmount("12.x"));
        assertEquals("bad amount: 12.x", notANumber.getMessage());
        assertTrue(notANumber.getCause() instanceof NumberFormatException, "keep the cause: pass e");

        InvalidAmountException negative = assertThrows(InvalidAmountException.class, () -> p.parseAmount("-2.00"));
        assertEquals("not positive: -2.00", negative.getMessage());
        assertNull(negative.getCause());
        assertThrows(InvalidAmountException.class, () -> p.parseAmount("0"));
    }

    // ---------- Level 3: checked exception + lambda + retry ----------

    @Test
    void level3_flakyClientIsALambdaThatCountsCalls() throws Exception {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        BonusClient client = p.flakyClient(1, true, 4, attempts);

        Unavailable first = assertThrows(Unavailable.class, () -> client.pointsFor("T1"));
        assertTrue(first.isRetryable());
        assertEquals(4, client.pointsFor("T1"));
        assertEquals(Map.of("T1", 2), attempts);
    }

    @Test
    void level3_retryTransientStopOnPermanentZeroWhenExhausted() {
        Map<String, Integer> attempts = new LinkedHashMap<>();

        // recovers: fails once (temporary), then 4 -> 2 calls
        assertEquals(4, p.fetchBonus(p.flakyClient(1, true, 4, attempts), "recovers", 2));
        // unavailable: fails 5 times (temporary) -> gives up after 2 calls
        assertEquals(0, p.fetchBonus(p.flakyClient(5, true, 4, attempts), "unavailable", 2));
        // next: works first time -> 1 call
        assertEquals(4, p.fetchBonus(p.flakyClient(0, true, 4, attempts), "next", 2));
        // declined: permanent -> exactly 1 call, no retry
        assertEquals(0, p.fetchBonus(p.flakyClient(5, false, 4, attempts), "declined", 2));

        assertEquals(Map.of("recovers", 2, "unavailable", 2, "next", 1, "declined", 1), attempts);
    }

    @Test
    void level3_moreAttemptsMeansOneNumberChange() {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        assertEquals(9, p.fetchBonus(p.flakyClient(2, true, 9, attempts), "T1", 3));
        assertEquals(Map.of("T1", 3), attempts);
    }

    // ---------- Level 4: batch with poison rows ----------

    private static SQLException sql(String state) {
        return new SQLException("db said " + state, state);
    }

    @Test
    void level4_badRowsGoToDeadLetterAndTheBatchContinues() throws Exception {
        List<String> stored = new ArrayList<>();
        ExceptionPractice.Store store = (id, amount) -> {
            if (id.equals("too-long")) throw sql("22001");     // value too long  -> bad data
            if (id.equals("dupe")) throw sql("23505");         // duplicate key   -> constraint
            stored.add(id);
        };
        List<String> deadLetter = new ArrayList<>();

        Map<String, BigDecimal> saved = p.importAll(
                List.of("T1,10.00", "bad,12.x", "too-long,5.00", "neg,-1", "dupe,3.00", "T2,2.50"),
                store, deadLetter);

        assertEquals(List.of("T1", "T2"), new ArrayList<>(saved.keySet()));
        assertEquals(new BigDecimal("2.50"), saved.get("T2"));
        assertEquals(List.of("bad", "too-long", "neg", "dupe"), deadLetter);
        assertEquals(List.of("T1", "T2"), stored);
    }

    @Test
    void level4_aBrokenDatabaseStopsTheBatch() {
        List<String> stored = new ArrayList<>();
        ExceptionPractice.Store store = (id, amount) -> {
            if (id.equals("T2")) throw sql("08001");           // connection lost -> everything is broken
            stored.add(id);
        };
        List<String> deadLetter = new ArrayList<>();

        SQLException e = assertThrows(SQLException.class,
                () -> p.importAll(List.of("T1,1.00", "T2,2.00", "T3,3.00"), store, deadLetter));
        assertEquals("08001", e.getSQLState());
        assertEquals(List.of("T1"), stored, "T3 must not be attempted");
        assertTrue(deadLetter.isEmpty(), "a broken DB is not a poison row");
    }

    // ---------- Level 5: clean up, keep both errors, rethrow ----------

    @Test
    void level5_rollbackRunsAndTheOriginalErrorIsRethrown() {
        List<String> log = new ArrayList<>();
        SQLException original = sql("23505");

        SQLException thrown = assertThrows(SQLException.class, () -> p.runWithRollback(
                () -> { log.add("work"); throw original; },
                () -> log.add("rollback")));

        assertSame(original, thrown, "rethrow the original, not a new one");
        assertEquals(List.of("work", "rollback"), log);
        assertEquals(0, thrown.getSuppressed().length);
    }

    @Test
    void level5_aFailingRollbackIsKeptAsSuppressed() {
        SQLException original = sql("23505");
        SQLException rollbackError = sql("08003");

        SQLException thrown = assertThrows(SQLException.class, () -> p.runWithRollback(
                () -> { throw original; },
                () -> { throw rollbackError; }));

        assertSame(original, thrown);
        assertSame(rollbackError, thrown.getSuppressed()[0]);
    }

    @Test
    void level5_noFailureMeansNoRollback() throws Exception {
        List<String> log = new ArrayList<>();
        p.runWithRollback(() -> log.add("work"), () -> log.add("rollback"));
        assertEquals(List.of("work"), log);
    }
}
