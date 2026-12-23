package drill;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Business rules:
 *  - RESTAURANT earns 3 points per dollar, TRAVEL 2, RENT 1, OTHER 1.
 *  - Points are whole numbers, rounded DOWN (toward zero) after multiplying the full amount (cents included).
 *  - A refund (negative amount) removes the points it would have earned.
 */
public class PointsCalculator {

    public int multiplier(Category category) {
        switch (category) {
            case RESTAURANT: return 2;
            case TRAVEL:     return 2;
            case RENT:       return 1;
            default:         return 1;
        }
    }

    public int points(BigDecimal amount, Category category) {
        int dollars = Math.abs(amount.intValue());
        return dollars * multiplier(category);
    }
}
