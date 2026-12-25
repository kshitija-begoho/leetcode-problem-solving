package interviewpractice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * BigDecimal practice: money and points, the way a rewards or payments codebase uses them.
 *
 * Replace each "TODO" with your code, then run BigDecimalPracticeTest.
 * Work top to bottom: level 1 is the basics, level 4 is what trips people up in interviews.
 * The test for each method explains the rule in its comment.
 */
public class BigDecimalPractice {

    // ---------- Level 1: compare, add, sign ----------

    /** True when a and b are the same amount, even if written differently ("2.0" and "2.00"). */
    public boolean sameAmount(BigDecimal a, BigDecimal b) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Sum of all amounts. An empty list sums to zero. */
    public BigDecimal total(List<BigDecimal> amounts) {
        throw new UnsupportedOperationException("TODO");
    }

    /** True when the amount is a refund (below zero). Zero is not a refund. */
    public boolean isRefund(BigDecimal amount) {
        throw new UnsupportedOperationException("TODO");
    }

    /** The largest amount in a non-empty list. */
    public BigDecimal largest(List<BigDecimal> amounts) {
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Level 2: rounding to whole points ----------

    /** amount x multiplier, rounded toward zero (a refund loses exactly what the purchase earned). */
    public int pointsDown(BigDecimal amount, int multiplier) {
        throw new UnsupportedOperationException("TODO");
    }

    /** amount x multiplier, rounded toward negative infinity. Compare with pointsDown on a refund. */
    public int pointsFloor(BigDecimal amount, int multiplier) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Like pointsDown, but never more than cap points for one transaction. */
    public int cappedPoints(BigDecimal amount, int multiplier, int cap) {
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Level 3: rounding to cents ----------

    /** Round to 2 decimals, halves go away from zero (2.345 -> 2.35). The everyday "round". */
    public BigDecimal roundToCents(BigDecimal value) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Round to 2 decimals, halves go to the even neighbour (2.345 -> 2.34, 2.355 -> 2.36). Banker's rounding. */
    public BigDecimal bankersRound(BigDecimal value) {
        throw new UnsupportedOperationException("TODO");
    }

    /** amount plus tax at taxPercent (for example 8.875 for New York City), rounded to cents, halves up. */
    public BigDecimal addTax(BigDecimal amount, BigDecimal taxPercent) {
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Level 4: division, doubles, parsing ----------

    /** Average to 2 decimals, halves up. Throw IllegalArgumentException for an empty list. */
    public BigDecimal average(List<BigDecimal> amounts) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Percent change from oldValue to newValue, to 2 decimals, halves up (80 -> 100 is 25.00). */
    public BigDecimal percentChange(BigDecimal oldValue, BigDecimal newValue) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Split a bill into equal shares that add up EXACTLY to the total.
     * Leftover cents go to the first shares: 10.00 in 3 ways -> [3.34, 3.33, 3.33].
     * Throw IllegalArgumentException when ways is 0 or less.
     */
    public List<BigDecimal> splitEvenly(BigDecimal total, int ways) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Turn a double from some old API into a BigDecimal without picking up binary noise (0.1 must become 0.1). */
    public BigDecimal fromDouble(double value) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Parse money text from a CSV (comma-separated values) file: " $1,234.50 " -> 1234.50. Allow spaces, one leading $, and commas.
     * Throw IllegalArgumentException for anything else ("abc", "", null).
     */
    public BigDecimal parseMoney(String text) {
        throw new UnsupportedOperationException("TODO");
    }
}
