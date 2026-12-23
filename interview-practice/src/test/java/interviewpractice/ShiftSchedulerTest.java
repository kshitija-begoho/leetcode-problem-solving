package interviewpractice;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShiftSchedulerTest {

    private final ShiftScheduler scheduler = new ShiftScheduler();

    @Test
    void level1_rejectsOverlapButAllowsAdjacentShiftsAndOtherEmployees() {
        assertTrue(scheduler.schedule("s1", "ana", 60, 120));
        assertFalse(scheduler.schedule("s2", "ana", 90, 150));
        assertTrue(scheduler.schedule("s2", "ana", 120, 180));
        assertTrue(scheduler.schedule("s3", "bo", 90, 150));
    }

    @Test
    void level1_validatesIntervalsAndFreesCanceledIds() {
        assertFalse(scheduler.schedule("s1", "ana", 60, 60));
        assertFalse(scheduler.schedule("s1", "ana", 70, 60));
        assertTrue(scheduler.schedule("s1", "ana", 60, 120));
        assertFalse(scheduler.schedule("s1", "bo", 0, 30));
        assertTrue(scheduler.cancel("s1"));
        assertFalse(scheduler.cancel("s1"));
        assertTrue(scheduler.schedule("s1", "ana", 60, 120));
    }

    @Test
    void level2_countsOnlyThePartsOfShiftsInsideTheWindow() {
        scheduler.schedule("s2", "ana", 150, 210);
        scheduler.schedule("s1", "ana", 60, 120);
        scheduler.schedule("s3", "bo", 90, 160);
        assertEquals(40, scheduler.minutesScheduled("ana", 90, 160));
        assertEquals(0, scheduler.minutesScheduled("ana", 120, 150));
    }

    @Test
    void level2_ignoresCanceledShiftsAndEmptyWindows() {
        scheduler.schedule("s1", "ana", 60, 120);
        assertEquals(0, scheduler.minutesScheduled("ana", 70, 70));
        assertEquals(0, scheduler.minutesScheduled("ana", 120, 60));
        assertEquals(0, scheduler.minutesScheduled("unknown", 0, 999));
        scheduler.cancel("s1");
        assertEquals(0, scheduler.minutesScheduled("ana", 60, 120));
    }

    @Test
    void level3_allowsMovingAShiftAcrossItsOwnOldInterval() {
        scheduler.schedule("s1", "ana", 60, 120);
        assertTrue(scheduler.reschedule("s1", "ana", 90, 150));
        assertEquals(0, scheduler.minutesScheduled("ana", 60, 90));
        assertEquals(60, scheduler.minutesScheduled("ana", 90, 150));
    }

    @Test
    void level3_rejectedReassignmentKeepsOriginalBooking() {
        scheduler.schedule("s1", "ana", 60, 120);
        scheduler.schedule("s2", "bo", 80, 100);
        assertFalse(scheduler.reschedule("unknown", "bo", 110, 130));
        assertFalse(scheduler.reschedule("s1", "bo", 75, 95));
        assertEquals(60, scheduler.minutesScheduled("ana", 60, 120));
        assertEquals(20, scheduler.minutesScheduled("bo", 60, 120));
        assertTrue(scheduler.reschedule("s1", "bo", 100, 120));
        assertEquals(0, scheduler.minutesScheduled("ana", 60, 120));
        assertEquals(40, scheduler.minutesScheduled("bo", 60, 120));
    }
}
