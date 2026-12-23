package interviewpractice;
import java.util.Map;
import java.util.HashMap;

/**
 * Schedule employee shifts using integer minutes on a shared timeline. Durations and totals
 * fit in an int. Mutating methods return true when the requested change succeeds.
 *
 * <p>Level 1. {@code schedule} returns false if the ID is already in use, the start is at or
 * after the end, or the shift overlaps another shift for the same employee. Shifts occupy
 * [start, end), so back-to-back shifts are allowed. {@code cancel} removes an existing shift
 * and frees its ID. Canceling an unknown shift returns false.
 *
 * <p>Level 2. {@code minutesScheduled} returns the total minutes an employee is scheduled
 * during [from, to). Count only the portions that fall inside the query window. Return zero
 * for an unknown employee or a query where {@code from >= to}.
 *
 * <p>Level 3. {@code reschedule} changes a shift's employee, start, or end in one operation.
 * Apply the same interval rules as scheduling, ignoring the shift being moved during the
 * conflict check. An unknown shift or invalid move returns false and leaves the schedule unchanged.
 */
public class ShiftScheduler {


//    <p>Level 1. {@code schedule} returns false if the ID is already in use, the start is at or
// * after the end, or the shift overlaps another shift for the same employee. Shifts occupy
// * [start, end), so back-to-back shifts are allowed. {@code cancel} removes an existing shift
// * and frees its ID. Canceling an unknown shift returns false.

    Map<String, Shift> shifts = new HashMap<>();
    static class Shift
    {
        String employeeId;
        int start;
        int end;
    }
    public boolean schedule(String shiftId, String employeeId, int start, int end) {
        if(start >= end)
        {
            return false;
        }
        if(!shifts.containsKey(shiftId))
        {
            if(isOverLapping(employeeId, start, end))
            {
                return false;
            }
        }

        Shift shift = new Shift();
        shift.employeeId = employeeId;
        shift.start = start;
        shift.end = end;
       return shifts.putIfAbsent(shiftId, shift) == null;
    }

    private boolean isOverLapping(String employeeId, int start, int end) {
        for(Map.Entry<String, Shift> shift: shifts.entrySet())
        {
            Shift shiftVal = shift.getValue();
            if(shiftVal.employeeId.equals(employeeId))
            {
                if(start > shiftVal.start && start < shiftVal.end)
                {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean cancel(String shiftId) {

        Shift shift = shifts.get(shiftId);
        if(shift == null)
        {
            return false;
        }
        shifts.remove(shiftId);
        return true;
    }

    public int minutesScheduled(String employeeId, int from, int to) {
        throw new UnsupportedOperationException();
    }

    public boolean reschedule(String shiftId, String employeeId, int start, int end) {
        throw new UnsupportedOperationException();
    }
}
