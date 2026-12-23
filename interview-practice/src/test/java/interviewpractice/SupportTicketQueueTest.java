package interviewpractice;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupportTicketQueueTest {

    private final SupportTicketQueue queue = new SupportTicketQueue();

    @Test
    void level1_opensAndClosesTicketsIndependently() {
        assertFalse(queue.isOpen("unknown"));
        assertFalse(queue.close("unknown"));
        assertTrue(queue.open("first", 1));
        assertTrue(queue.open("second", 1));
        assertTrue(queue.close("first"));
        assertFalse(queue.isOpen("first"));
        assertTrue(queue.isOpen("second"));
        assertFalse(queue.close("first"));
    }

    @Test
    void level1_rejectsDuplicateIdsEvenAfterClosing() {
        assertTrue(queue.open("ticket", 1));
        assertFalse(queue.open("ticket", 3));
        assertTrue(queue.close("ticket"));
        assertFalse(queue.open("ticket", 3));
        assertFalse(queue.isOpen("ticket"));
    }

    @Test
    void level2_usesPriorityThenCreationOrder() {
        queue.open("old-low", 1);
        queue.open("z-high", 5);
        queue.open("a-high", 5);
        assertEquals(Optional.of("z-high"), queue.nextTicket());
        assertEquals(Optional.of("z-high"), queue.nextTicket());
        queue.close("z-high");
        assertEquals(Optional.of("a-high"), queue.nextTicket());
    }

    @Test
    void level2_returnsEmptyWhenThereAreNoOpenTickets() {
        assertEquals(Optional.empty(), queue.nextTicket());
        queue.open("ticket", -1);
        assertEquals(Optional.of("ticket"), queue.nextTicket());
        queue.close("ticket");
        assertEquals(Optional.empty(), queue.nextTicket());
    }

    @Test
    void level3_assignmentKeepsTicketOpenAndBusyAgentCannotClaimAgain() {
        queue.open("first", 2);
        queue.open("second", 1);
        assertEquals(Optional.of("first"), queue.assignNext("ana"));
        assertTrue(queue.isOpen("first"));
        assertEquals(Optional.of("second"), queue.nextTicket());
        assertEquals(Optional.empty(), queue.assignNext("ana"));
        assertTrue(queue.close("first"));
        assertEquals(Optional.of("second"), queue.assignNext("ana"));
        assertEquals(Optional.empty(), queue.assignNext("bo"));
    }

    @Test
    void level3_releasingATicketRestoresItsOriginalPositionAndFreesAgent() {
        queue.open("first", 2);
        queue.open("second", 2);
        assertFalse(queue.release("first"));
        assertEquals(Optional.of("first"), queue.assignNext("ana"));
        assertTrue(queue.release("first"));
        assertFalse(queue.release("first"));
        assertEquals(Optional.of("first"), queue.nextTicket());
        assertEquals(Optional.of("first"), queue.assignNext("ana"));
    }

    @Test
    void level4_mergeKeepsHigherPriorityAndEarlierQueuePosition() {
        queue.open("duplicate", 5);
        queue.open("other", 5);
        queue.open("survivor", 1);

        assertTrue(queue.mergeTickets("survivor", "duplicate"));
        assertTrue(queue.isOpen("survivor"));
        assertFalse(queue.isOpen("duplicate"));
        assertFalse(queue.close("duplicate"));
        assertFalse(queue.open("duplicate", 10));
        assertEquals(Optional.of("survivor"), queue.nextTicket());
        assertEquals(Optional.of("survivor"), queue.assignNext("ana"));
        assertTrue(queue.release("survivor"));
        assertEquals(Optional.of("survivor"), queue.nextTicket());
        assertTrue(queue.close("survivor"));
        assertEquals(Optional.of("other"), queue.nextTicket());
    }

    @Test
    void level4_mergeMovesAssignmentToAnUnassignedSurvivor() {
        queue.open("duplicate", 10);
        queue.open("survivor", 5);
        queue.open("spare", 1);
        assertEquals(Optional.of("duplicate"), queue.assignNext("ana"));

        assertTrue(queue.mergeTickets("survivor", "duplicate"));
        assertEquals(Optional.of("spare"), queue.nextTicket());
        assertEquals(Optional.empty(), queue.assignNext("ana"));
        assertFalse(queue.release("duplicate"));
        assertTrue(queue.release("survivor"));
        assertEquals(Optional.of("survivor"), queue.assignNext("ana"));
    }

    @Test
    void level4_mergeKeepsTheSurvivorsAgentAndFreesTheOtherAgent() {
        queue.open("survivor", 10);
        queue.open("duplicate", 8);
        queue.open("spare", 7);
        assertEquals(Optional.of("survivor"), queue.assignNext("ana"));
        assertEquals(Optional.of("duplicate"), queue.assignNext("bo"));

        assertTrue(queue.mergeTickets("survivor", "duplicate"));
        assertEquals(Optional.empty(), queue.assignNext("ana"));
        assertEquals(Optional.of("spare"), queue.assignNext("bo"));
        assertTrue(queue.release("survivor"));
        queue.open("new-high", 9);
        assertEquals(Optional.of("survivor"), queue.assignNext("ana"));
    }

    @Test
    void level4_invalidMergesLeaveQueueAndAssignmentsUnchanged() {
        queue.open("assigned", 10);
        queue.open("waiting", 5);
        queue.open("closed", 1);
        queue.close("closed");
        assertEquals(Optional.of("assigned"), queue.assignNext("ana"));

        assertFalse(queue.mergeTickets("assigned", "assigned"));
        assertFalse(queue.mergeTickets("missing", "assigned"));
        assertFalse(queue.mergeTickets("assigned", "missing"));
        assertFalse(queue.mergeTickets("closed", "assigned"));
        assertFalse(queue.mergeTickets("assigned", "closed"));
        assertTrue(queue.isOpen("assigned"));
        assertFalse(queue.isOpen("closed"));
        assertEquals(Optional.of("waiting"), queue.nextTicket());
        assertEquals(Optional.empty(), queue.assignNext("ana"));
        assertTrue(queue.release("assigned"));
    }
}
