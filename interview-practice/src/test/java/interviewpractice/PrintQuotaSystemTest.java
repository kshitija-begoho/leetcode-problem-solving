package interviewpractice;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrintQuotaSystemTest {

    private final PrintQuotaSystem system = new PrintQuotaSystem();

    @Test
    void level1_createsQueuesAndUpdatesQuotaIndependently() {
        assertTrue(system.createQueue(1, "design"));
        assertTrue(system.createQueue(1, "sales"));
        assertEquals(OptionalLong.of(0), system.remainingPages(1, "design"));
        assertEquals(OptionalLong.of(20), system.grantPages(2, "design", 20));
        assertEquals(OptionalLong.of(25), system.grantPages(3, "design", 5));
        assertEquals(OptionalLong.of(15), system.printNow(4, "design", 10));
        assertFalse(system.createQueue(5, "design"));
        assertEquals(OptionalLong.of(15), system.remainingPages(5, "design"));
        assertEquals(OptionalLong.of(0), system.printNow(6, "design", 15));
        assertEquals(OptionalLong.of(0), system.remainingPages(6, "sales"));
    }

    @Test
    void level1_rejectsMissingQueuesAndInvalidPageCounts() {
        assertEquals(OptionalLong.empty(), system.remainingPages(1, "design"));
        assertEquals(OptionalLong.empty(), system.grantPages(1, "design", 10));
        assertEquals(OptionalLong.empty(), system.printNow(1, "design", 1));
        assertTrue(system.createQueue(2, "design"));
        assertEquals(OptionalLong.of(10), system.grantPages(3, "design", 10));
        assertEquals(OptionalLong.empty(), system.grantPages(4, "design", 0));
        assertEquals(OptionalLong.empty(), system.grantPages(4, "design", -1));
        assertEquals(OptionalLong.empty(), system.printNow(5, "design", 0));
        assertEquals(OptionalLong.empty(), system.printNow(5, "design", -1));
        assertEquals(OptionalLong.empty(), system.printNow(6, "design", 11));
        assertEquals(OptionalLong.of(10), system.remainingPages(6, "design"));
    }

    @Test
    void level1_supportsQuotasLargerThanAnInt() {
        system.createQueue(1, "design");
        assertEquals(OptionalLong.of(3_000_000_000L), system.grantPages(2, "design", 3_000_000_000L));
        assertEquals(OptionalLong.of(1_000_000_000L), system.printNow(3, "design", 2_000_000_000L));
        assertEquals(OptionalLong.of(1_000_000_000L), system.remainingPages(4, "design"));
    }

    @Test
    void level2_ranksPrintedPagesAndBreaksTiesByQueueId() {
        assertEquals(List.of(), system.topQueues(0, 3));
        system.createQueue(1, "zeta");
        system.createQueue(1, "alpha");
        system.createQueue(1, "office");
        system.createQueue(1, "beta");
        system.grantPages(2, "office", 1_000);
        system.grantPages(2, "zeta", 20);
        system.grantPages(2, "alpha", 25);
        system.grantPages(2, "beta", 30);
        system.printNow(3, "alpha", 5);
        system.printNow(3, "alpha", 10);
        system.printNow(4, "zeta", 15);
        system.printNow(4, "beta", 20);
        assertEquals(OptionalLong.empty(), system.printNow(5, "zeta", 6));

        assertEquals(List.of("beta(20)", "alpha(15)"), system.topQueues(6, 2));
        assertEquals(List.of("beta(20)", "alpha(15)", "zeta(15)", "office(0)"),
                system.topQueues(6, 8));
        assertEquals(List.of(), system.topQueues(6, 0));
    }

    @Test
    void level3_reservesQuotaAndCompletesAllJobsAtTheirDueTime() {
        system.createQueue(1, "design");
        system.grantPages(2, "design", 30);
        assertEquals(Optional.of("job1"), system.schedulePrint(3, "design", 8, 7));
        assertEquals(Optional.of("job2"), system.schedulePrint(4, "design", 6, 6));
        assertEquals(OptionalLong.of(16), system.remainingPages(5, "design"));
        assertEquals(OptionalLong.empty(), system.printNow(6, "design", 17));
        assertEquals(List.of("design(0)"), system.topQueues(9, 1));
        assertFalse(system.cancelPrint(10, "design", "job1"));
        assertEquals(List.of("design(14)"), system.topQueues(10, 1));
        assertEquals(OptionalLong.of(16), system.remainingPages(11, "design"));
        assertFalse(system.cancelPrint(12, "design", "job2"));
        assertEquals(List.of("design(14)"), system.topQueues(12, 1));
    }

    @Test
    void level3_rejectedSchedulesDontUseIdsAndCancellationRestoresQuotaOnce() {
        system.createQueue(1, "design");
        system.createQueue(1, "sales");
        system.grantPages(2, "design", 20);
        assertEquals(Optional.empty(), system.schedulePrint(3, "missing", 6, 10));
        assertEquals(Optional.empty(), system.schedulePrint(3, "design", 21, 10));
        assertEquals(Optional.empty(), system.schedulePrint(3, "design", 0, 10));
        assertEquals(Optional.empty(), system.schedulePrint(3, "design", 6, 0));
        assertEquals(Optional.of("job1"), system.schedulePrint(3, "design", 6, 10));
        assertFalse(system.cancelPrint(4, "sales", "job1"));
        assertEquals(OptionalLong.of(14), system.remainingPages(4, "design"));
        assertTrue(system.cancelPrint(5, "design", "job1"));
        assertFalse(system.cancelPrint(5, "design", "job1"));
        assertEquals(OptionalLong.of(20), system.remainingPages(13, "design"));
        assertEquals(List.of("design(0)", "sales(0)"), system.topQueues(13, 2));
        assertEquals(Optional.of("job2"), system.schedulePrint(14, "design", 20, 1));
        assertEquals(List.of("design(20)", "sales(0)"), system.topQueues(15, 2));
    }

    @Test
    void level4_transfersQuotaPrintedTotalsAndJobsInEveryState() {
        system.createQueue(1, "design");
        system.createQueue(1, "sales");
        system.grantPages(2, "design", 30);
        system.grantPages(2, "sales", 20);
        system.printNow(3, "sales", 4);
        system.schedulePrint(4, "design", 5, 3);
        system.schedulePrint(5, "design", 6, 20);
        system.schedulePrint(6, "design", 7, 20);
        assertTrue(system.cancelPrint(6, "design", "job2"));

        assertTrue(system.mergeQueues(7, "sales", "design"));
        assertEquals(OptionalLong.of(34), system.remainingPages(7, "sales"));
        assertEquals(List.of("sales(9)"), system.topQueues(7, 2));
        assertEquals(Optional.of("COMPLETED"), system.jobStatus(7, "sales", "job1"));
        assertEquals(Optional.of("CANCELED"), system.jobStatus(7, "sales", "job2"));
        assertEquals(Optional.of("PENDING"), system.jobStatus(7, "sales", "job3"));
        assertEquals(Optional.empty(), system.jobStatus(7, "design", "job3"));
        assertFalse(system.cancelPrint(8, "design", "job3"));
        assertFalse(system.createQueue(8, "design"));
        assertEquals(OptionalLong.empty(), system.remainingPages(8, "design"));
        assertEquals(Optional.of("PENDING"), system.jobStatus(25, "sales", "job3"));
        assertEquals(Optional.of("COMPLETED"), system.jobStatus(26, "sales", "job3"));
        assertEquals(List.of("sales(16)"), system.topQueues(26, 2));
        assertEquals(OptionalLong.of(34), system.remainingPages(26, "sales"));
    }

    @Test
    void level4_rejectsInvalidMergesAndAllowsSurvivorToCancelMigratedJobs() {
        system.createQueue(1, "design");
        system.createQueue(1, "sales");
        system.grantPages(2, "design", 10);
        system.grantPages(2, "sales", 5);
        system.schedulePrint(3, "design", 7, 10);
        assertFalse(system.mergeQueues(4, "design", "design"));
        assertFalse(system.mergeQueues(4, "missing", "design"));
        assertFalse(system.mergeQueues(4, "design", "missing"));
        assertEquals(OptionalLong.of(3), system.remainingPages(4, "design"));
        assertEquals(Optional.empty(), system.jobStatus(4, "sales", "job1"));

        assertTrue(system.mergeQueues(5, "sales", "design"));
        assertTrue(system.cancelPrint(6, "sales", "job1"));
        assertEquals(OptionalLong.of(15), system.remainingPages(6, "sales"));
        assertEquals(Optional.of("CANCELED"), system.jobStatus(13, "sales", "job1"));
        assertEquals(List.of("sales(0)"), system.topQueues(13, 2));
    }
}
