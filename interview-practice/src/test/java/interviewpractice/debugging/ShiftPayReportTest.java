package interviewpractice.debugging;

import java.util.List;

import interviewpractice.debugging.ShiftPayReport.Shift;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShiftPayReportTest {

    private final ShiftPayReport report = new ShiftPayReport();

    @Test
    void paysForAShiftFullyInsideTheWindow() {
        assertEquals(300, report.calculatePay(List.of(new Shift(10, 40, 10)), 0, 50));
    }

    @Test
    void clipsTimeAtTheStartOfTheWindow() {
        assertEquals(200, report.calculatePay(List.of(new Shift(10, 40, 10)), 20, 50));
    }

    @Test
    void clipsTimeAtTheEndOfTheWindow() {
        assertEquals(100, report.calculatePay(List.of(new Shift(10, 40, 10)), 0, 20));
    }

    @Test
    void usesEachShiftsOwnRateEvenWhenShiftsArriveOutOfOrder() {
        List<Shift> shifts = List.of(new Shift(40, 50, 20), new Shift(10, 20, 5));

        assertEquals(250, report.calculatePay(shifts, 0, 60));
    }

    @Test
    void paysNothingForTouchingBoundariesAndEmptyWindows() {
        List<Shift> shifts = List.of(new Shift(0, 10, 5), new Shift(20, 30, 5));

        assertEquals(0, report.calculatePay(shifts, 10, 20));
        assertEquals(0, report.calculatePay(shifts, 5, 5));
        assertEquals(0, report.calculatePay(shifts, 8, 4));
        assertEquals(0, report.calculatePay(List.of(), 0, 10));
    }
}
