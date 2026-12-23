package interviewpractice;

import java.util.*;

/**
 * Manage open support tickets, their priority, and their assignment to agents.
 *
 * <p>Level 1. {@code open} adds a ticket with the given priority and returns false if the ID
 * has ever been used. {@code close} returns true only when it closes an open ticket.
 * {@code isOpen} returns false for unknown and closed tickets.
 *
 * <p>Level 2. {@code nextTicket} previews the highest-priority open ticket without changing
 * anything. Larger numbers have higher priority. Break ties by earliest successful open call.
 * Return an empty optional when no ticket qualifies.
 *
 * <p>Level 3. {@code nextTicket} now considers only unassigned tickets. {@code assignNext}
 * uses the same order, returns the chosen ID, and assigns it to the agent. An agent can hold
 * one open ticket at a time. If the agent is busy or there is no unassigned ticket, return an
 * empty optional. {@code release} returns true only for an assigned open ticket and puts it
 * back in the queue with its original priority and creation order. Closing an assigned ticket
 * also frees its agent.
 *
 * <p>Level 4. {@code mergeTickets} combines two distinct open tickets under the surviving ID.
 * Return false and change nothing if either ticket is unknown or closed, or if both IDs are the
 * same. The survivor takes the higher priority and the earlier creation order of the two
 * tickets. Both {@code nextTicket} and {@code assignNext} use these values when the survivor is
 * unassigned, including after a release. The absorbed ticket is closed and its ID stays used.
 * If the survivor already has an agent, keep that assignment and free the absorbed ticket's
 * agent, if any. Otherwise move the absorbed ticket's assignment to the survivor, if any.
 * Return true after a successful merge.
 */
public class SupportTicketQueue {

    Map<String, Ticket> tickets = new LinkedHashMap<>();
    Set<String> assignedAgents = new HashSet<String>();
    static class Ticket
    {
        int priority;
        String status;//open/close
        boolean isAssigned;
        String agentId;
        public int getPriority()
        {
            return priority;
        }
    }

    public boolean open(String ticketId, int priority) {
        Ticket ticket = new Ticket();
        ticket.priority = priority;
        ticket.status = "o";
        return tickets.putIfAbsent(ticketId, ticket) == null;

    }

    //returns true only when it closes an open ticket.
    public boolean close(String ticketId) {
        Ticket ticket = tickets.get(ticketId);
        if(ticket == null || ticket.status.equals("c"))
        {
            return false;
        }
        ticket.status = "c";
        freeAgent(ticket);
        return true;
    }

    //@code isOpen} returns false for unknown and closed tickets.
    public boolean isOpen(String ticketId) {
        Ticket ticket = tickets.get(ticketId);
        if(ticket == null || ticket.status.equals("c"))
        {
            return false;
        }
        return true;
    }
//    * <p>Level 2. {@code nextTicket} previews the highest-priority open ticket without changing
// * anything. Larger numbers have higher priority. Break ties by earliest successful open call.
// * Return an empty optional when no ticket qualifies.

    public Optional<String> nextTicket() {
        Comparator<Ticket> priorityAsc = Comparator.comparingInt(Ticket::getPriority);
        Comparator<Map.Entry<String,Ticket>> mapPriorityAsc = Map.Entry.comparingByValue(priorityAsc);
        Comparator<Map.Entry<String,Ticket>> mapPriorityDesc = mapPriorityAsc.reversed();
        return tickets.entrySet().stream().filter(entry -> entry.getValue().status.equals("o") && !entry.getValue().isAssigned).min(mapPriorityDesc).map(Map.Entry::getKey);

    }

//    * <p>Level 3. {@code nextTicket} now considers only unassigned tickets. {@code assignNext}
// * uses the same order, returns the chosen ID, and assigns it to the agent. An agent can hold
// * one open ticket at a time. If the agent is busy or there is no unassigned ticket, return an
// * empty optional. {@code release} returns true only for an assigned open ticket and puts it
// * back in the queue with its original priority and creation order. Closing an assigned ticket
// * also frees its agent.

    public Optional<String> assignNext(String agentId) {
        Optional<String> ticketId = nextTicket();
        if(ticketId.isEmpty() || assignedAgents.contains(agentId))
        {
            return Optional.empty();
        }
        Ticket ticket = tickets.get(ticketId.get());
        ticket.agentId = agentId;
        ticket.isAssigned = true;
        assignedAgents.add(agentId);
        return ticketId;
    }

    //{@code release} returns true only for an assigned open ticket and puts it
    // * back in the queue with its original priority and creation order. Closing an assigned ticket
// * also frees its agent.
    public boolean release(String ticketId) {

        Ticket ticket = tickets.get(ticketId);
        if(ticket == null || !ticket.status.equals("o") || !ticket.isAssigned)
        {
            return false;
        }
        freeAgent(ticket);
        return true;
    }

    //helper to free agent
    private void freeAgent(Ticket ticket)
    {
        if(ticket.isAssigned)
        {
            assignedAgents.remove(ticket.agentId);
        }
        ticket.agentId = null;
        ticket.isAssigned = false;

    }

    public boolean mergeTickets(String survivingId, String absorbedId) {
        throw new UnsupportedOperationException();
    }
}
