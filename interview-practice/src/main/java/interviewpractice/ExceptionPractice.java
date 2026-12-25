package interviewpractice;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Exception handling practice. Fill in every method marked TODO, then run ExceptionPracticeTest.
 *
 * Formula for every try: Fix it, Wrap it, or Let it fly. Log once at the top.
 * Companion page: "C: Java exception handling deep dive".
 */
public class ExceptionPractice {

    // ================= Level 1: try / catch / finally basics =================

    /** Parse text as an int. If it is not a number, return fallback. (Fix it.) */
    public int parseOrDefault(String text, int fallback) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Record the order blocks run in. Append "try", then throw IllegalStateException if fail is true,
     * append "catch" in the catch block, and "finally" in the finally block. Join with spaces.
     * fail=true -> "try catch finally", fail=false -> "try finally".
     */
    public String traceOrder(boolean fail) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * True if the compiler forces callers to catch or declare this type (checked).
     * Unchecked = RuntimeException or Error, or any subclass of them.
     */
    public boolean isChecked(Class<? extends Throwable> type) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // ================= Level 2: custom exceptions + wrapping =================

    /** Unchecked custom exception for bad input rows. Keep the message and the cause. */
    public static class InvalidAmountException extends RuntimeException {
        public InvalidAmountException(String message) {
            // TODO: pass the message to the parent
        }

        public InvalidAmountException(String message, Throwable cause) {
            // TODO: pass the message AND the cause to the parent
        }
    }

    /**
     * Parse a money amount.
     * - Not a number -> throw InvalidAmountException("bad amount: " + text, cause) (Wrap it, keep the cause).
     * - Zero or negative -> throw InvalidAmountException("not positive: " + text) (no cause: nothing went wrong in Java).
     */
    public BigDecimal parseAmount(String text) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // ================= Level 3: checked exception + lambda + retry =================

    /** Checked: the bonus service is down. retryable=true means temporary, false means permanent. */
    public static final class Unavailable extends Exception {
        private final boolean retryable;

        public Unavailable(boolean retryable) {
            super(retryable ? "Temporary bonus-service error" : "Permanent bonus-service error");
            this.retryable = retryable;   // given: same as your bilt-coding-round BonusClient
        }

        public boolean isRetryable() {
            return retryable;
        }
    }

    @FunctionalInterface
    public interface BonusClient {
        int pointsFor(String id) throws Unavailable;
    }

    /**
     * Return a fake client (as a lambda) that counts calls per id in attempts using merge,
     * throws new Unavailable(retryable) for the first failuresBeforeSuccess calls of each id,
     * and returns points after that.
     */
    public BonusClient flakyClient(int failuresBeforeSuccess, boolean retryable, int points,
                                   Map<String, Integer> attempts) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Ask the client up to maxAttempts times.
     * Success -> return the points. Permanent error -> return 0 at once. All attempts failed -> return 0.
     */
    public int fetchBonus(BonusClient client, String id, int maxAttempts) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // ================= Level 4: a batch with poison rows =================

    /** The bottom layer: it only reports problems (throws), it never decides. */
    @FunctionalInterface
    public interface Store {
        void save(String id, BigDecimal amount) throws SQLException;
    }

    /**
     * Import rows like "T1,12.50" in order. Return what was saved (id -> amount, in input order).
     * - A row whose amount fails parseAmount -> add its id to deadLetter, continue.
     * - store.save throws SQLException with SQLState starting "22" or "23" (bad data / constraint)
     *   -> add the id to deadLetter, continue.
     * - Any other SQLException (e.g. "08001" connection lost) -> stop: let it fly to the caller.
     */
    public Map<String, BigDecimal> importAll(List<String> rows, Store store, List<String> deadLetter)
            throws SQLException {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // ================= Level 5: clean up, keep both errors, rethrow =================

    @FunctionalInterface
    public interface Step {
        void run() throws Exception;
    }

    /**
     * Run work. If it throws, run rollback, then rethrow the ORIGINAL exception.
     * If rollback also throws, attach the rollback error with addSuppressed (don't lose either one).
     */
    public void runWithRollback(Step work, Step rollback) throws Exception {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }
}
