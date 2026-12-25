package interviewpractice;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Each test runs the lambda from the question and compares the REAL result with your prediction. */
class LambdaReadingPracticeTest {

    private final LambdaReadingPractice p = new LambdaReadingPractice();

    static class Unavailable extends Exception { }

    @FunctionalInterface
    interface Client { int pointsFor(String id) throws Unavailable; }

    static int callSafely(Client client, String id) {
        try {
            return client.pointsFor(id);
        } catch (Unavailable e) {
            return -1;
        }
    }

    // ---------- Level 1 ----------

    @Test void q01_function() {
        Function<Integer, Integer> doubleIt = x -> x * 2;
        assertEquals(doubleIt.apply(5), p.q01());
    }

    @Test void q02_biFunction() {
        BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;
        assertEquals(add.apply(3, 4), p.q02());
    }

    @Test void q03_supplier() {
        Supplier<Integer> four = () -> 4;
        assertEquals(four.get(), p.q03());
    }

    @Test void q04_predicate() {
        Predicate<String> isEmpty = s -> s.isEmpty();
        assertEquals(isEmpty.test(""), p.q04());
    }

    // ---------- Level 2 ----------

    @Test void q05_methodReference() {
        Function<String, Integer> len = String::length;
        assertEquals(len.apply("bilt"), p.q05());
    }

    @Test void q06_mergeWithIntegerSum() {
        Map<String, Integer> counts = new LinkedHashMap<>(Map.of("T1", 1));
        counts.merge("T1", 1, Integer::sum);
        counts.merge("T2", 1, Integer::sum);
        assertEquals(counts.toString(), p.q06());
    }

    @Test void q07_consumerMethodReference() {
        List<String> seen = new ArrayList<>();
        Consumer<String> record = seen::add;
        record.accept("x");
        record.accept("y");
        assertEquals(seen.size(), p.q07());
    }

    // ---------- Level 3 ----------

    @Test void q08_blockLambda() {
        Function<Integer, String> grade = n -> {
            if (n >= 90) return "A";
            return "B";
        };
        assertEquals(grade.apply(85), p.q08());
    }

    @Test void q09_lambdaWithState() {
        int[] calls = {0};
        Supplier<Integer> next = () -> {
            calls[0]++;
            return calls[0] * 10;
        };
        next.get();
        next.get();
        assertEquals(next.get(), p.q09());
    }

    // ---------- Level 4 ----------

    @Test void q10_runsWhenCalledNotWhenWritten() {
        List<String> log = new ArrayList<>();
        Runnable r = () -> log.add("ran");
        log.add("before");
        r.run();
        log.add("after");
        assertEquals(log, p.q10());
    }

    @Test void q11_neverCalledNeverRuns() {
        List<String> log = new ArrayList<>();
        Supplier<String> lazy = () -> { log.add("called"); return "x"; };
        assertEquals(log.size(), p.q11());
    }

    // ---------- Level 5 ----------

    private final Client client = id -> {
        if (id.startsWith("X")) throw new Unavailable();
        return id.length();
    };

    @Test void q12_throwingLambdaHappyPath() {
        assertEquals(callSafely(client, "ABC"), p.q12());
    }

    @Test void q13_throwingLambdaCaught() {
        assertEquals(callSafely(client, "X1"), p.q13());
    }

    @Test void q14_flakyFakeCountsCalls() {
        Map<String, Integer> attempts = new LinkedHashMap<>();
        Client flaky = id -> {
            int attempt = attempts.merge(id, 1, Integer::sum);
            if (attempt == 1) throw new Unavailable();
            return 4;
        };
        callSafely(flaky, "R");
        callSafely(flaky, "R");
        callSafely(flaky, "N");
        assertEquals(attempts.toString(), p.q14());
    }

    // ---------- Level 6 ----------

    @Test void q15_comparatorLambdas() {
        List<String> names = new ArrayList<>(List.of("Ben", "Asha", "Eli", "Al"));
        Comparator<String> byLength = Comparator.comparing(String::length);
        names.sort(byLength.thenComparing(Comparator.naturalOrder()));
        assertEquals(names, p.q15());
    }

    @Test void q16_streamFilterMap() {
        assertEquals(List.of(1, 2, 3, 4).stream().filter(n -> n % 2 == 0).map(n -> n * 10).toList(), p.q16());
    }

    @Test void q17_andThen() {
        Function<Integer, Integer> plusOne = x -> x + 1;
        Function<Integer, Integer> timesTwo = x -> x * 2;
        assertEquals(plusOne.andThen(timesTwo).apply(3), p.q17());
    }
}
