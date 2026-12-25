package interviewpractice;

import java.util.List;

/**
 * Lambda READING practice: no lambdas to write here, only lambdas to read.
 *
 * For each question, read the lambda in the comment (the test runs the same code), PREDICT the
 * result, and replace the TODO with your answer. Then run LambdaReadingPracticeTest.
 * A red test shows the real answer: re-read the lambda and work out why before moving on.
 *
 * How to read any lambda out loud:   (inputs) -> result
 *   x -> x * 2              "given x, give back x times 2"
 *   (a, b) -> a + b         "given a and b, give back a plus b"
 *   () -> 4                 "given nothing, give back 4"
 *   id -> { ...; return 4; } "given id, run these lines, then give back 4"
 *   String::length          "given a String s, give back s.length()"
 *
 * And the one rule that confused you: a lambda does NOTHING until someone calls its method
 * (apply, test, get, accept, run, or your own interface's method such as pointsFor).
 *
 * Companion: "C: Fix-the-failing-tests round guide", chapter 2 (Lambdas and functional interfaces).
 */
public class LambdaReadingPractice {

    // ---------- Level 1: one line, one value ----------

    /** Function<Integer, Integer> doubleIt = x -> x * 2;          doubleIt.apply(5) = ? */
    public int q01() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /** BiFunction<Integer, Integer, Integer> add = (a, b) -> a + b;   add.apply(3, 4) = ? */
    public int q02() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /** Supplier<Integer> four = () -> 4;                         four.get() = ? */
    public int q03() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /** Predicate<String> isEmpty = s -> s.isEmpty();             isEmpty.test("") = ? */
    public boolean q04() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    // ---------- Level 2: method references ----------

    /** Function<String, Integer> len = String::length;           len.apply("bilt") = ? */
    public int q05() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /**
     * Map<String, Integer> counts = new LinkedHashMap<>(Map.of("T1", 1));
     * counts.merge("T1", 1, Integer::sum);
     * counts.merge("T2", 1, Integer::sum);
     * counts.toString() = ?      (write it exactly as Java prints a map, e.g. "{A=1, B=2}")
     */
    public String q06() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /**
     * List<String> seen = new ArrayList<>();
     * Consumer<String> record = seen::add;
     * record.accept("x"); record.accept("y");
     * seen.size() = ?
     */
    public int q07() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    // ---------- Level 3: block lambdas (with braces and return) ----------

    /**
     * Function<Integer, String> grade = n -> {
     *     if (n >= 90) return "A";
     *     return "B";
     * };
     * grade.apply(85) = ?
     */
    public String q08() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /**
     * int[] calls = {0};
     * Supplier<Integer> next = () -> {
     *     calls[0]++;
     *     return calls[0] * 10;
     * };
     * next.get(); next.get();
     * next.get() = ?      (the THIRD call)
     */
    public int q09() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    // ---------- Level 4: WHEN does it run? ----------

    /**
     * List<String> log = new ArrayList<>();
     * Runnable r = () -> log.add("ran");     // written here...
     * log.add("before");
     * r.run();                               // ...but runs here
     * log.add("after");
     * log = ?      (as a List, e.g. List.of("a", "b"))
     */
    public List<String> q10() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /**
     * List<String> log = new ArrayList<>();
     * Supplier<String> lazy = () -> { log.add("called"); return "x"; };
     * // lazy is never called
     * log.size() = ?
     */
    public int q11() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    // ---------- Level 5: lambdas that throw (your BonusClient shape) ----------

    /**
     * interface Client { int pointsFor(String id) throws Unavailable; }   // Unavailable is checked
     * Client client = id -> {
     *     if (id.startsWith("X")) throw new Unavailable();
     *     return id.length();
     * };
     * int callSafely(String id) {
     *     try { return client.pointsFor(id); }
     *     catch (Unavailable e) { return -1; }
     * }
     * callSafely("ABC") = ?
     */
    public int q12() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /** Same client and callSafely as q12.     callSafely("X1") = ? */
    public int q13() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /**
     * Map<String, Integer> attempts = new LinkedHashMap<>();
     * Client flaky = id -> {
     *     int attempt = attempts.merge(id, 1, Integer::sum);
     *     if (attempt == 1) throw new Unavailable();
     *     return 4;
     * };
     * callSafely-with-flaky("R"); callSafely-with-flaky("R"); callSafely-with-flaky("N");
     * attempts.toString() = ?
     */
    public String q14() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    // ---------- Level 6: lambdas you'll meet in real code ----------

    /**
     * List<String> names = new ArrayList<>(List.of("Ben", "Asha", "Eli", "Al"));
     * Comparator<String> byLength = Comparator.comparing(String::length);
     * names.sort(byLength.thenComparing(Comparator.naturalOrder()));
     * names = ?
     */
    public List<String> q15() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /** List.of(1, 2, 3, 4).stream().filter(n -> n % 2 == 0).map(n -> n * 10).toList() = ? */
    public List<Integer> q16() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }

    /**
     * Function<Integer, Integer> plusOne = x -> x + 1;
     * Function<Integer, Integer> timesTwo = x -> x * 2;
     * plusOne.andThen(timesTwo).apply(3) = ?      (andThen = "first this, then that")
     */
    public int q17() {
        throw new UnsupportedOperationException("TODO: your prediction");
    }
}
