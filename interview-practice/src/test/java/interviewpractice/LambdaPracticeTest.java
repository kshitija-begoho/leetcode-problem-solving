package interviewpractice;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import interviewpractice.LambdaPractice.PointsClient;
import interviewpractice.LambdaPractice.Unavailable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LambdaPracticeTest {

    private final LambdaPractice p = new LambdaPractice();

    // ---------- Level 1 ----------

    @Test
    void level1_namedClassAnonymousClassAndLambdaAllBehaveTheSame() throws Exception {
        // Three spellings of one idea: an object with a pointsFor method.
        // Hook: a lambda is a one-method class with the boilerplate deleted.
        PointsClient named = p.fixedAsNamedClass(4);
        PointsClient anonymous = p.fixedAsAnonymousClass(4);
        PointsClient lambda = p.fixedAsLambda(4);

        assertEquals(4, named.pointsFor("T1"));
        assertEquals(4, anonymous.pointsFor("T1"));
        assertEquals(4, lambda.pointsFor("T1"));
        assertTrue(named instanceof LambdaPractice.FixedPointsClient);
    }

    // ---------- Level 2 ----------

    @Test
    void level2_aLambdaRunsOnlyWhenCalled() {
        // Writing or passing a lambda runs nothing. It's like giving someone your phone number.
        Map<String, Integer> calls = new LinkedHashMap<>();
        Supplier<Integer> counter = p.countingSupplier(calls);
        assertTrue(calls.isEmpty(), "creating the supplier must not run it");

        assertEquals(1, counter.get());   // now it runs
        assertEquals(2, counter.get());   // and again
        assertEquals(Map.of("get", 2), calls);
    }

    // ---------- Level 3 ----------

    @Test
    void level3_standardFunctionalInterfaces() {
        assertEquals(5, p.lengthOf().apply("hello"));
        assertTrue(p.isNegative().test(-3));
        assertFalse(p.isNegative().test(0));
        assertEquals(7, p.adder().apply(3, 4));
        assertEquals("HI!", p.shout().apply("hi"));

        List<String> out = new ArrayList<>();
        var consumer = p.appendTo(out);
        consumer.accept("a");
        consumer.accept("b");
        assertEquals(List.of("a", "b"), out);
    }

    // ---------- Level 4 ----------

    @Test
    void level4_flakyClientFailsThenRecovers() throws Exception {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        PointsClient client = p.flakyClient(attempts, 1, 4);   // fail once, then 4 points
        assertTrue(attempts.isEmpty(), "nothing called yet");

        try {
            client.pointsFor("recovers");
            throw new AssertionError("first call should throw Unavailable");
        } catch (Unavailable expected) {
            // attempt 1: down
        }
        assertEquals(4, client.pointsFor("recovers"));         // attempt 2: works
        assertEquals(Map.of("recovers", 2), attempts);
    }

    @Test
    void level4_callWithRetryStopsAtFirstSuccessOrGivesUp() {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        assertEquals(4, p.callWithRetry(p.flakyClient(attempts, 2, 4), "slow", 3));   // fails twice, 3rd works
        assertEquals(3, attempts.get("slow"));

        Map<String, Integer> attempts2 = new LinkedHashMap<>();
        assertEquals(-1, p.callWithRetry(p.flakyClient(attempts2, 5, 4), "down", 3)); // never works within 3
        assertEquals(3, attempts2.get("down"));                                       // and stops at the limit
    }

    @Test
    void level4_yourBonusClientTestRebuilt() {
        // The same fake ChatGPT wrote, now with PointsClient. Read it: you know every piece now.
        Map<String, Integer> attempts = new LinkedHashMap<>();
        PointsClient fake = id -> {
            int attempt = attempts.merge(id, 1, Integer::sum);   // the key picks the box, +1 inside
            if (id.equals("unavailable") || (id.equals("recovers") && attempt == 1)) {
                throw new Unavailable(id);
            }
            return 4;
        };

        Map<String, Integer> result = p.processAll(List.of("recovers", "unavailable", "next"), fake, 3);

        assertEquals(Map.of("recovers", 4, "unavailable", -1, "next", 4), result);
        assertEquals(List.of("recovers", "unavailable", "next"), new ArrayList<>(result.keySet())); // order kept
        // The call trace, proved: recovers 2 calls, unavailable 3 (the limit), next 1.
        assertEquals(Map.of("recovers", 2, "unavailable", 3, "next", 1), attempts);
    }
}
