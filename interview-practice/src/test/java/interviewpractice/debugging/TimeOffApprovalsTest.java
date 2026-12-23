package interviewpractice.debugging;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

import interviewpractice.debugging.TimeOffApprovals.Status;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeOffApprovalsTest {

    private final TimeOffApprovals approvals = new TimeOffApprovals(Map.of("ana", 16, "bo", 8));

    @Test
    void deductsOnApprovalAndRestoresAnApprovedRequestOnlyOnce() {
        assertTrue(approvals.submit("request-1", "ana", 8));
        assertEquals(OptionalInt.of(16), approvals.remainingHours("ana"));
        assertTrue(approvals.approve("request-1"));
        assertEquals(OptionalInt.of(8), approvals.remainingHours("ana"));
        assertTrue(approvals.cancel("request-1"));
        assertFalse(approvals.cancel("request-1"));
        assertFalse(approvals.approve("request-1"));
        assertEquals(OptionalInt.of(16), approvals.remainingHours("ana"));
    }

    @Test
    void cannotApproveTheSameRequestTwiceEvenWithEnoughHours() {
        approvals.submit("request-1", "ana", 4);
        assertTrue(approvals.approve("request-1"));
        assertFalse(approvals.approve("request-1"));
        assertEquals(OptionalInt.of(12), approvals.remainingHours("ana"));
        assertEquals(Optional.of(Status.APPROVED), approvals.status("request-1"));
    }

    @Test
    void cancelingAPendingRequestKeepsHoursUnchanged() {
        approvals.submit("request-1", "ana", 4);
        assertTrue(approvals.cancel("request-1"));
        assertEquals(Optional.of(Status.CANCELED), approvals.status("request-1"));
        assertEquals(OptionalInt.of(16), approvals.remainingHours("ana"));
        assertEquals(OptionalInt.of(8), approvals.remainingHours("bo"));
    }

    @Test
    void insufficientHoursLeaveTheRequestPendingAndBalanceIntact() {
        approvals.submit("request-1", "bo", 9);
        assertFalse(approvals.approve("request-1"));
        assertEquals(Optional.of(Status.PENDING), approvals.status("request-1"));
        assertEquals(OptionalInt.of(8), approvals.remainingHours("bo"));
    }

    @Test
    void rejectsInvalidSubmissionsAndUnknownRequests() {
        assertFalse(approvals.submit("request-1", "missing", 4));
        assertFalse(approvals.submit("request-1", "ana", 0));
        assertTrue(approvals.submit("request-1", "ana", 4));
        assertFalse(approvals.submit("request-1", "bo", 4));
        assertFalse(approvals.approve("missing"));
        assertFalse(approvals.cancel("missing"));
        assertEquals(Optional.empty(), approvals.status("missing"));
        assertEquals(OptionalInt.empty(), approvals.remainingHours("missing"));
    }
}
