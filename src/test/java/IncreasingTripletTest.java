import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

public class IncreasingTripletTest {

    @Test
    void example1_allIncreasing() {
        int[] nums = {1, 2, 3, 4, 5};
        System.out.println("Expected: true");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void example2_allDecreasing() {
        int[] nums = {5, 4, 3, 2, 1};
        System.out.println("Expected: false");
        assertFalse(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void example3_mixed() {
        int[] nums = {2, 1, 5, 0, 4, 6};
        System.out.println("Expected: true");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void shortArrays() {
        int[] one = {1};
        int[] two = {1, 2};
        System.out.println("Expected: false for length 1 and 2");
        assertFalse(new IncreasingTriplet().increasingTriplet(one));
        assertFalse(new IncreasingTriplet().increasingTriplet(two));
    }

    @Test
    void duplicatesOnly() {
        int[] nums = {2, 2, 2, 2};
        System.out.println("Expected: false");
        assertFalse(new IncreasingTriplet().increasingTriplet(nums));
    }

    //@Test
    void negativeNumbers() {
        int[] nums = {-3, -2, -1, 0};
        System.out.println("Expected: true");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void trickyPattern() {
        // pattern where a naive algorithm may fail if not careful
        int[] nums = {5, 1, 5, 0, 4, 6};
        System.out.println("Expected: true");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void case_1_6_2_5_1() {
        int[] nums = {1, 6, 2, 5, 1};
        System.out.println("Expected: true for [1,6,2,5,1]");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void userProvidedCase() {
        int[] nums = {20, 100, 10, 12, 5, 13};
        System.out.println("Expected: true for [20,100,10,12,5,13]");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void largeValueEdge() {
        int[] nums = {4, 5, 2147483647, 1, 2};
        System.out.println("Expected: true for [4,5,2147483647,1,2]");
        assertTrue(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void repeatingPattern_noTriplet() {
        int[] nums = {2,1,0,2,0,2,0,2,0,2,0,1};
        System.out.println("Expected: false for [2,1,0,2,0,2,0,2,0,2,0,1]");
        assertFalse(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void descendingAfterEarlyPeak_noTriplet() {
        int[] nums = {0, 4, 2, 1, 0, -1, -3};
        System.out.println("Expected: false for [0,4,2,1,0,-1,-3]");
        assertFalse(new IncreasingTriplet().increasingTriplet(nums));
    }

    @Test
    void largeDescendingInput_noTriplet_finishesFast() {
        int[] nums = new int[50_000];
        for (int i = 0; i < nums.length; i++) {
            nums[i] = nums.length - i;
        }

        System.out.println("Expected: false for large descending input");
        assertTimeoutPreemptively(Duration.ofSeconds(1), () ->
                assertFalse(new IncreasingTriplet().increasingTriplet(nums)));
    }
    @Test
    void leetcodeMaxAlternatingTwoValues_noTriplet_finishesFast() {
        int[] nums = new int[500_000];
        for (int i = 0; i < nums.length; i++) {
            nums[i] = (i % 2 == 0) ? 1 : 2;
        }

        System.out.println("Expected: false for LeetCode max-size alternating [1,2] input");
        assertTimeoutPreemptively(Duration.ofSeconds(1), () ->
                assertFalse(new IncreasingTriplet().increasingTriplet(nums)));
    }
}
