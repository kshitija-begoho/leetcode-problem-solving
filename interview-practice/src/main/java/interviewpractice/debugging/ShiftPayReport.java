package interviewpractice.debugging;

import java.util.List;

/**
 * Debugging exercise. Calculate gross pay in whole cents for one employee within a requested
 * window. Each shift has a fixed rate in cents per minute and pays only for minutes that
 * overlap the window. Shift and window endpoints are half-open: [start, end).
 *
 * <p>Shifts are valid, do not overlap, and can be supplied in any order. A window with
 * {@code fromMinute >= toMinute} pays zero. The total fits in a long.
 */
public class ShiftPayReport {

    public long calculatePay(List<Shift> shifts, long fromMinute, long toMinute) {
        if (shifts.isEmpty() || fromMinute >= toMinute) {
            return 0;
        }

       // long rate = shifts.get(0).centsPerMinute();
        long total = 0;
        for (Shift shift : shifts) {
            if (shift.endMinute() <= fromMinute || shift.startMinute() >= toMinute) {
                continue;
            }

            long start = Math.max(shift.startMinute(), fromMinute);
           // long end = shift.endMinute();
            long end = Math.min(shift.endMinute(), toMinute);
           // total += (end - start) * rate;
            total += (end - start) * shift.centsPerMinute();
        }
        return total;
    }

    public record Shift(long startMinute, long endMinute, long centsPerMinute) {
    }
}
