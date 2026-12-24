package interviewpractice;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BigDecimalPracticeTest {

    private final BigDecimalPractice p = new BigDecimalPractice();

    private static BigDecimal bd(String s) {
        return new BigDecimal(s);
    }

    // ---------- Level 1 ----------

    @Test
    void level1_sameAmountIgnoresTrailingZeros() {
        // equals() also compares the scale, so "2.0".equals("2.00") is false. Which method compares only the value?
        assertNotEquals(bd("2.0"), bd("2.00"));
        assertTrue(p.sameAmount(bd("2.0"), bd("2.00")));
        assertFalse(p.sameAmount(bd("2.00"), bd("2.01")));
    }

    @Test
    void level1_totalAddsAllAndEmptyIsZero() {
        // BigDecimal is immutable: add() returns a new value, it does not change the one you call it on.
        assertTrue(p.sameAmount(bd("40.64"), p.total(List.of(bd("19.99"), bd("12.25"), bd("8.40")))));
        assertTrue(p.sameAmount(BigDecimal.ZERO, p.total(List.of())));
    }

    @Test
    void level1_isRefundOnlyBelowZero() {
        assertTrue(p.isRefund(bd("-15.75")));
        assertFalse(p.isRefund(bd("0.00")));
        assertFalse(p.isRefund(bd("15.75")));
    }

    @Test
    void level1_largestFindsMax() {
        assertEquals(bd("400.00"), p.largest(List.of(bd("80.10"), bd("400.00"), bd("-15.75"))));
    }

    // ---------- Level 2 ----------

    @Test
    void level2_pointsDownRoundsTowardZero() {
        assertEquals(59, p.pointsDown(bd("19.99"), 3));   // 59.97 -> 59
        assertEquals(-59, p.pointsDown(bd("-19.99"), 3)); // -59.97 -> -59: the refund removes what was earned
        assertEquals(0, p.pointsDown(bd("0.33"), 3));     // 0.99 -> 0
    }

    @Test
    void level2_pointsFloorRoundsTowardNegativeInfinity() {
        // Same for purchases, different for refunds. Hook: DOWN = drop the decimals, FLOOR = fall to the left.
        assertEquals(59, p.pointsFloor(bd("19.99"), 3));
        assertEquals(-60, p.pointsFloor(bd("-19.99"), 3));
    }

    @Test
    void level2_cappedPointsNeverAboveCap() {
        assertEquals(1000, p.cappedPoints(bd("1500.00"), 1, 1000));
        assertEquals(999, p.cappedPoints(bd("999.99"), 1, 1000));
    }

    // ---------- Level 3 ----------

    @Test
    void level3_roundToCentsHalfUp() {
        // assertEquals on BigDecimal checks scale too, so the answer must have exactly 2 decimals.
        assertEquals(bd("2.35"), p.roundToCents(bd("2.345")));
        assertEquals(bd("2.34"), p.roundToCents(bd("2.344")));
        assertEquals(bd("-2.35"), p.roundToCents(bd("-2.345")));
        assertEquals(bd("7.00"), p.roundToCents(bd("7")));
    }

    @Test
    void level3_bankersRoundHalfEven() {
        assertEquals(bd("2.34"), p.bankersRound(bd("2.345")));
        assertEquals(bd("2.36"), p.bankersRound(bd("2.355")));
        assertEquals(bd("2.35"), p.bankersRound(bd("2.346")));  // not a half, so normal rounding
    }

    @Test
    void level3_addTaxRoundsToCents() {
        assertEquals(bd("108.88"), p.addTax(bd("100.00"), bd("8.875"))); // 108.875 -> 108.88
        assertEquals(bd("21.76"), p.addTax(bd("19.99"), bd("8.875")));   // 21.7641... -> 21.76
    }

    // ---------- Level 4 ----------

    @Test
    void level4_averageNeedsAScaleWhenDividing() {
        // bd("1").divide(bd("3")) throws ArithmeticException (1/3 never ends). Give divide() a scale and a RoundingMode.
        assertThrows(ArithmeticException.class, () -> bd("1").divide(bd("3")));
        assertEquals(bd("10.00"), p.average(List.of(bd("10.00"), bd("10.00"), bd("10.01"))));
        assertEquals(bd("1.50"), p.average(List.of(bd("1"), bd("2"))));
        assertThrows(IllegalArgumentException.class, () -> p.average(List.of()));
    }

    @Test
    void level4_percentChange() {
        assertEquals(bd("25.00"), p.percentChange(bd("80"), bd("100")));
        assertEquals(bd("33.33"), p.percentChange(bd("3"), bd("4")));
        assertEquals(bd("-50.00"), p.percentChange(bd("200"), bd("100")));
    }

    @Test
    void level4_splitEvenlyAddsUpExactly() {
        assertEquals(List.of(bd("3.34"), bd("3.33"), bd("3.33")), p.splitEvenly(bd("10.00"), 3));
        assertEquals(List.of(bd("25.00"), bd("25.00"), bd("25.00"), bd("25.00")), p.splitEvenly(bd("100.00"), 4));
        assertEquals(List.of(bd("0.02"), bd("0.02"), bd("0.01")), p.splitEvenly(bd("0.05"), 3));
        assertThrows(IllegalArgumentException.class, () -> p.splitEvenly(bd("10.00"), 0));
    }

    @Test
    void level4_fromDoubleAvoidsBinaryNoise() {
        // new BigDecimal(0.1) is 0.1000000000000000055511151231257827... because 0.1 can't be stored exactly as a double.
        assertNotEquals(bd("0.1"), new BigDecimal(0.1));
        assertEquals(bd("0.1"), p.fromDouble(0.1));
        assertEquals(bd("19.99"), p.fromDouble(19.99));
    }

    @Test
    void level4_parseMoneyFromCsvText() {
        assertEquals(bd("1234.50"), p.parseMoney(" $1,234.50 "));
        assertEquals(bd("-15.75"), p.parseMoney("-15.75"));
        assertEquals(bd("8.40"), p.parseMoney("8.40"));
        assertThrows(IllegalArgumentException.class, () -> p.parseMoney("abc"));
        assertThrows(IllegalArgumentException.class, () -> p.parseMoney(""));
        assertThrows(IllegalArgumentException.class, () -> p.parseMoney(null));
    }
}
