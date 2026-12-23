package interviewpractice;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BankingSystemTest {

    private static final long DAY_MS = 86_400_000L;

    private final BankingSystem bank = new BankingSystem();

    @Test
    void level1_createsAnEmptyAccountAndReturnsUpdatedBalances() {
        assertTrue(bank.createAccount(0, "ana"));
        assertEquals(OptionalLong.of(0), bank.balance(0, "ana"));
        assertEquals(OptionalLong.of(100), bank.deposit(1, "ana", 100));
        assertEquals(OptionalLong.of(75), bank.pay(2, "ana", 25));
        assertEquals(OptionalLong.of(0), bank.pay(3, "ana", 75));
    }

    @Test
    void level1_duplicateAccountDoesNotResetBalance() {
        assertTrue(bank.createAccount(1, "ana"));
        assertEquals(OptionalLong.of(3_000_000_000L), bank.deposit(2, "ana", 3_000_000_000L));
        assertFalse(bank.createAccount(3, "ana"));
        assertEquals(OptionalLong.of(3_000_000_000L), bank.balance(4, "ana"));
        assertTrue(bank.createAccount(5, "bo"));
        assertEquals(OptionalLong.of(0), bank.balance(5, "bo"));
    }

    @Test
    void level1_rejectsUnknownAccountsAndInvalidAmountsWithoutChangingBalance() {
        bank.createAccount(1, "ana");
        bank.deposit(2, "ana", 50);
        assertEquals(OptionalLong.empty(), bank.deposit(3, "unknown", 20));
        assertEquals(OptionalLong.empty(), bank.pay(4, "unknown", 20));
        assertEquals(OptionalLong.empty(), bank.balance(5, "unknown"));
        assertEquals(OptionalLong.empty(), bank.deposit(6, "ana", 0));
        assertEquals(OptionalLong.empty(), bank.pay(7, "ana", -1));
        assertEquals(OptionalLong.empty(), bank.pay(8, "ana", 51));
        assertEquals(OptionalLong.of(50), bank.balance(9, "ana"));
    }

    @Test
    void level2_ranksByTotalActivityRegardlessOfBalance() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.deposit(3, "ana", 100);
        bank.deposit(4, "bo", 120);
        bank.pay(5, "ana", 100);
        assertEquals(List.of("ana(200)", "bo(120)"), bank.topActivity(6, 2));
        assertEquals(List.of("ana(200)"), bank.topActivity(7, 1));
    }

    @Test
    void level2_breaksActivityTiesByAccountIdAndIncludesZeroActivity() {
        bank.createAccount(1, "BB");
        bank.createAccount(2, "Aa");
        bank.createAccount(3, "idle");
        bank.deposit(4, "BB", 100);
        bank.deposit(5, "Aa", 100);
        assertEquals(List.of("Aa(100)", "BB(100)", "idle(0)"), bank.topActivity(6, 10));
    }

    @Test
    void level2_ignoresRejectedTransactionsAndHandlesEmptyRanking() {
        assertEquals(List.of(), bank.topActivity(0, 3));
        bank.createAccount(1, "ana");
        bank.deposit(2, "ana", 40);
        assertEquals(OptionalLong.empty(), bank.pay(3, "ana", 41));
        assertEquals(OptionalLong.empty(), bank.deposit(4, "missing", 90));
        assertEquals(List.of("ana(40)"), bank.topActivity(5, 3));
        assertEquals(List.of(), bank.topActivity(6, 0));
    }

    @Test
    void level3_pendingTransferHoldsFundsAndDoesNotCountTowardActivity() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.deposit(3, "ana", 100);
        assertEquals(Optional.of("transfer1"), bank.transfer(4, "ana", "bo", 80));
        assertEquals(OptionalLong.of(20), bank.balance(5, "ana"));
        assertEquals(OptionalLong.of(0), bank.balance(5, "bo"));
        assertEquals(OptionalLong.empty(), bank.pay(6, "ana", 21));
        assertEquals(List.of("ana(100)", "bo(0)"), bank.topActivity(7, 2));
    }

    @Test
    void level3_onlyTargetCanAcceptAndActivityCountsExactlyOnce() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.createAccount(3, "cam");
        bank.deposit(4, "ana", 100);
        bank.transfer(5, "ana", "bo", 60);
        assertFalse(bank.acceptTransfer(6, "ana", "transfer1"));
        assertFalse(bank.acceptTransfer(7, "cam", "transfer1"));
        assertFalse(bank.acceptTransfer(8, "bo", "missing"));
        assertTrue(bank.acceptTransfer(9, "bo", "transfer1"));
        assertFalse(bank.acceptTransfer(10, "bo", "transfer1"));
        assertEquals(OptionalLong.of(40), bank.balance(11, "ana"));
        assertEquals(OptionalLong.of(60), bank.balance(11, "bo"));
        assertEquals(List.of("ana(160)", "bo(60)", "cam(0)"), bank.topActivity(12, 3));
    }

    @Test
    void level3_rejectedTransfersDoNotChangeBalancesOrConsumeIds() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.deposit(3, "ana", 50);
        assertEquals(Optional.empty(), bank.transfer(4, "missing", "bo", 1));
        assertEquals(Optional.empty(), bank.transfer(5, "ana", "missing", 1));
        assertEquals(Optional.empty(), bank.transfer(6, "ana", "ana", 1));
        assertEquals(Optional.empty(), bank.transfer(7, "ana", "bo", 0));
        assertEquals(Optional.empty(), bank.transfer(8, "ana", "bo", 51));
        assertEquals(OptionalLong.of(50), bank.balance(9, "ana"));
        assertEquals(Optional.of("transfer1"), bank.transfer(10, "ana", "bo", 25));
        assertEquals(Optional.of("transfer2"), bank.transfer(10, "ana", "bo", 25));
        assertEquals(OptionalLong.of(0), bank.balance(10, "ana"));
    }

    @Test
    void level3_canAcceptAtDeadlineAndRejectsOneMillisecondLater() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.deposit(3, "ana", 100);
        bank.transfer(10, "ana", "bo", 30);
        bank.transfer(11, "ana", "bo", 20);
        assertTrue(bank.acceptTransfer(DAY_MS + 10, "bo", "transfer1"));
        assertFalse(bank.acceptTransfer(DAY_MS + 12, "bo", "transfer2"));
        assertEquals(OptionalLong.of(70), bank.balance(DAY_MS + 12, "ana"));
        assertEquals(OptionalLong.of(30), bank.balance(DAY_MS + 12, "bo"));
        assertEquals(List.of("ana(130)", "bo(30)"), bank.topActivity(DAY_MS + 13, 2));
    }

    @Test
    void level3_refundsStaggeredHoldsBeforeReadsAndDeposits() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.deposit(3, "ana", 100);
        bank.transfer(10, "ana", "bo", 40);
        bank.transfer(20, "ana", "bo", 25);
        assertEquals(OptionalLong.of(35), bank.balance(DAY_MS + 10, "ana"));
        assertEquals(OptionalLong.of(75), bank.balance(DAY_MS + 11, "ana"));
        assertEquals(List.of("ana(100)", "bo(0)"), bank.topActivity(DAY_MS + 20, 2));
        assertEquals(OptionalLong.of(110), bank.deposit(DAY_MS + 21, "ana", 10));
        assertEquals(OptionalLong.of(0), bank.pay(DAY_MS + 21, "ana", 110));
        assertEquals(OptionalLong.of(0), bank.balance(DAY_MS + 200, "ana"));
        assertEquals(List.of("ana(220)", "bo(0)"), bank.topActivity(DAY_MS + 200, 2));
    }

    @Test
    void level3_refundsAllOverdueTransfersAndNeverReusesTheirIds() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.deposit(3, "ana", 100);
        bank.transfer(10, "ana", "bo", 70);
        bank.transfer(10, "ana", "bo", 30);
        long later = DAY_MS + 500;
        assertEquals(Optional.of("transfer3"), bank.transfer(later, "ana", "bo", 100));
        assertFalse(bank.acceptTransfer(later, "bo", "transfer1"));
        assertFalse(bank.acceptTransfer(later, "bo", "transfer2"));
        assertTrue(bank.acceptTransfer(later, "bo", "transfer3"));
        assertEquals(OptionalLong.of(0), bank.balance(later + DAY_MS + 1, "ana"));
        assertEquals(OptionalLong.of(100), bank.balance(later + DAY_MS + 1, "bo"));
    }

    @Test
    void level4_mergeCombinesBalanceAndActivityAndRetiresAbsorbedId() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.createAccount(3, "cam");
        bank.deposit(4, "ana", 100);
        bank.pay(5, "ana", 20);
        bank.deposit(6, "bo", 40);
        bank.deposit(7, "cam", 140);
        assertFalse(bank.mergeAccounts(8, "ana", "ana"));
        assertFalse(bank.mergeAccounts(9, "missing", "bo"));
        assertTrue(bank.mergeAccounts(10, "ana", "bo"));
        assertFalse(bank.mergeAccounts(11, "ana", "bo"));
        assertFalse(bank.createAccount(12, "bo"));
        assertEquals(OptionalLong.empty(), bank.balance(13, "bo"));
        assertEquals(OptionalLong.of(120), bank.balance(13, "ana"));
        assertEquals(List.of("ana(160)", "cam(140)"), bank.topActivity(14, 3));
    }

    @Test
    void level4_mergeRedirectsPendingTransfersAndCancelsInternalHolds() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.createAccount(3, "cam");
        bank.deposit(4, "ana", 100);
        bank.deposit(5, "bo", 80);
        bank.deposit(6, "cam", 100);
        bank.transfer(7, "bo", "cam", 30);
        bank.transfer(8, "cam", "bo", 20);
        bank.transfer(9, "ana", "bo", 10);
        bank.transfer(10, "bo", "ana", 15);
        assertTrue(bank.mergeAccounts(11, "ana", "bo"));
        assertEquals(OptionalLong.of(150), bank.balance(11, "ana"));
        assertFalse(bank.acceptTransfer(12, "ana", "transfer3"));
        assertFalse(bank.acceptTransfer(13, "ana", "transfer4"));
        assertFalse(bank.acceptTransfer(14, "bo", "transfer2"));
        assertTrue(bank.acceptTransfer(15, "ana", "transfer2"));
        assertTrue(bank.acceptTransfer(16, "cam", "transfer1"));
        assertEquals(OptionalLong.of(170), bank.balance(17, "ana"));
        assertEquals(OptionalLong.of(110), bank.balance(17, "cam"));
        assertEquals(List.of("ana(230)", "cam(150)"), bank.topActivity(18, 2));
    }

    @Test
    void level4_transferredHoldKeepsItsDeadlineAndRefundsTheSurvivingSource() {
        bank.createAccount(1, "ana");
        bank.createAccount(2, "bo");
        bank.createAccount(3, "cam");
        bank.deposit(4, "ana", 10);
        bank.deposit(5, "bo", 100);
        bank.transfer(10, "bo", "cam", 80);
        assertTrue(bank.mergeAccounts(20, "ana", "bo"));
        assertEquals(OptionalLong.of(30), bank.balance(DAY_MS + 10, "ana"));
        assertEquals(OptionalLong.of(110), bank.balance(DAY_MS + 11, "ana"));
        assertFalse(bank.acceptTransfer(DAY_MS + 12, "cam", "transfer1"));
        assertEquals(List.of("ana(110)", "cam(0)"), bank.topActivity(DAY_MS + 13, 2));
    }
}
