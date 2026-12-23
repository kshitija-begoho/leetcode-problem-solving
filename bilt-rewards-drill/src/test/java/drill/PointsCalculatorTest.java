package drill;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PointsCalculatorTest {
    private final PointsCalculator calc = new PointsCalculator();

    @Test
    void onePointPerDollarForOther() {
        assertEquals(10, calc.points(new BigDecimal("10.00"), Category.OTHER));
    }

    @Test
    void doublePointsForTravel() {
        assertEquals(200, calc.points(new BigDecimal("100.00"), Category.TRAVEL));
    }

    @Test
    void calculatesTriplePointsForRestaurants() {
        assertEquals(60, calc.points(new BigDecimal("20.00"), Category.RESTAURANT));
    }

    @Test
    void centsCountBeforeRoundingDown() {
        // 19.99 * 3 = 59.97 -> 59 points (round down AFTER multiplying)
        assertEquals(59, calc.points(new BigDecimal("19.99"), Category.RESTAURANT));
    }

    @Test
    void refundRemovesPoints() {
        assertEquals(-30, calc.points(new BigDecimal("-10.00"), Category.RESTAURANT));
    }
}
