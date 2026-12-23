package interviewpractice;

import java.util.OptionalLong;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PayrollLedgerTest {

    private final PayrollLedger ledger = new PayrollLedger();

    @Test
    void level1_employeeAndSignedAdjustments() {
        assertEquals(OptionalLong.empty(), ledger.balance("ana"));
        assertTrue(ledger.addEmployee("ana"));
        assertEquals(OptionalLong.of(0), ledger.balance("ana"));
        assertTrue(ledger.record("txn1", "ana", 100, 10));
        assertTrue(ledger.record("txn2", "ana", -150, 20));
        assertFalse(ledger.addEmployee("ana"));
        assertEquals(OptionalLong.of(-50), ledger.balance("ana"));
    }

    @Test
    void level1_validatesAdjustmentsAndTracksIdsAcrossEmployees() {
        ledger.addEmployee("ana");
        ledger.addEmployee("bo");
        assertFalse(ledger.record("txn1", "unknown", 100, 10));
        assertFalse(ledger.record("txn1", "ana", 0, 10));
        assertTrue(ledger.record("txn1", "ana", 100, 10));
        assertFalse(ledger.record("txn1", "bo", 100, 10));
        assertEquals(OptionalLong.of(0), ledger.balance("bo"));
    }

    @Test
    void level2_reportIncludesStartAndExcludesEndForOutOfOrderPostings() {
        ledger.addEmployee("ana");
        ledger.addEmployee("bo");
        ledger.record("txn1", "ana", 100, 20);
        ledger.record("txn2", "ana", 300, 10);
        ledger.record("txn3", "ana", -50, 15);
        ledger.record("txn4", "bo", 99, 15);
        assertEquals(250, ledger.totalBetween("ana", 10, 20));
        assertEquals(100, ledger.totalBetween("ana", 20, 21));
    }

    @Test
    void level2_emptyOrReversedWindowsAndUnknownEmployeeReturnZero() {
        ledger.addEmployee("ana");
        ledger.record("txn1", "ana", 100, 10);
        assertEquals(0, ledger.totalBetween("ana", 10, 10));
        assertEquals(0, ledger.totalBetween("ana", 11, 10));
        assertEquals(0, ledger.totalBetween("unknown", 0, 20));
    }

    @Test
    void level3_transferPostsBothSidesAtTheSameTimestamp() {
        ledger.addEmployee("ana");
        ledger.addEmployee("bo");
        ledger.record("txn1", "ana", 100, 10);
        assertTrue(ledger.transfer("txn2", "ana", "bo", 100, 20));
        assertEquals(OptionalLong.of(0), ledger.balance("ana"));
        assertEquals(OptionalLong.of(100), ledger.balance("bo"));
        assertEquals(-100, ledger.totalBetween("ana", 20, 21));
        assertEquals(100, ledger.totalBetween("bo", 20, 21));
        assertFalse(ledger.record("txn2", "ana", 100, 20));
    }

    @Test
    void level3_failedTransfersChangeNeitherBalanceAndLeaveIdAvailable() {
        ledger.addEmployee("ana");
        ledger.addEmployee("bo");
        ledger.record("txn1", "ana", 100, 10);
        assertFalse(ledger.transfer("txn2", "ana", "bo", 101, 20));
        assertFalse(ledger.transfer("txn2", "ana", "unknown", 50, 20));
        assertFalse(ledger.transfer("txn2", "ana", "ana", 50, 20));
        assertFalse(ledger.transfer("txn2", "ana", "bo", 0, 20));
        assertFalse(ledger.transfer("txn1", "ana", "bo", 50, 20));
        assertEquals(OptionalLong.of(100), ledger.balance("ana"));
        assertEquals(OptionalLong.of(0), ledger.balance("bo"));
        assertTrue(ledger.transfer("txn2", "ana", "bo", 50, 20));
    }

    @Test
    void level4_reversesATransferAsNewPostingsWithoutErasingHistory() {
        ledger.addEmployee("ana");
        ledger.addEmployee("bo");
        ledger.record("seed", "ana", 100, 10);
        ledger.transfer("original", "ana", "bo", 70, 20);
        ledger.record("spent", "bo", -70, 25);
        assertTrue(ledger.reverse("undo", "original", 30));
        assertEquals(OptionalLong.of(100), ledger.balance("ana"));
        assertEquals(OptionalLong.of(-70), ledger.balance("bo"));
        assertEquals(-70, ledger.totalBetween("ana", 20, 30));
        assertEquals(70, ledger.totalBetween("ana", 30, 31));
        assertEquals(-70, ledger.totalBetween("bo", 30, 31));
    }

    @Test
    void level4_validatesReversalAndPreventsRepeatedReversals() {
        ledger.addEmployee("ana");
        ledger.record("original", "ana", -100, 10);
        assertFalse(ledger.reverse("undo", "missing", 20));
        assertFalse(ledger.reverse("undo", "original", 9));
        assertFalse(ledger.reverse("original", "original", 20));
        assertTrue(ledger.reverse("undo", "original", 20));
        assertFalse(ledger.reverse("retry", "original", 30));
        assertFalse(ledger.reverse("retry", "undo", 30));
        assertFalse(ledger.record("undo", "ana", 1, 30));
        assertEquals(OptionalLong.of(0), ledger.balance("ana"));
    }
}
