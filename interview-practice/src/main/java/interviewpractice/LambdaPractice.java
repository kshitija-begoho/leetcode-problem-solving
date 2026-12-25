package interviewpractice;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Lambdas, functional interfaces and test fakes: the pattern in your BonusClient test.
 *
 * Replace each "TODO" with your code, then run LambdaPracticeTest. Work top to bottom.
 * Level 4 rebuilds the exact retry test ChatGPT gave you, so by then it should read easily.
 *
 * Words: a FUNCTIONAL INTERFACE is an interface with exactly one abstract method.
 * A LAMBDA is a short way to write an object that implements one.
 */
public class LambdaPractice {

    /** Like your BonusClient: one method, so a lambda can stand in for it. */
    @FunctionalInterface
    public interface PointsClient {
        int pointsFor(String id) throws Unavailable;
    }

    /** Like BonusClient.Unavailable: "the server is down, try again later". */
    public static class Unavailable extends Exception {
        public Unavailable(String id) {
            super("unavailable: " + id);
        }
    }

    // ---------- Level 1: the same client written 3 ways ----------

    /** A PointsClient that always returns `points`, written as a NAMED class. Finish FixedPointsClient below and return one. */
    public PointsClient fixedAsNamedClass(int points) {
        throw new UnsupportedOperationException("TODO");
    }

    /** The same, written as an ANONYMOUS class: new PointsClient() { @Override public int pointsFor(String id) { ... } } */
    public PointsClient fixedAsAnonymousClass(int points) {
        throw new UnsupportedOperationException("TODO");
    }

    /** The same, written as a LAMBDA: id -> ... */
    public PointsClient fixedAsLambda(int points) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Finish this class: a field for the points, a constructor, and pointsFor returning the field. */
    static class FixedPointsClient implements PointsClient {
        FixedPointsClient(int points) {
            // TODO: save points in a field
        }

        @Override
        public int pointsFor(String id) {
            throw new UnsupportedOperationException("TODO");
        }
    }

    // ---------- Level 2: a lambda runs when it is CALLED, not when it is written ----------

    /**
     * A Supplier that, every time get() is called, records the call with
     * calls.merge("get", 1, Integer::sum) and returns the new count.
     * Creating it must NOT record anything.
     */
    public Supplier<Integer> countingSupplier(Map<String, Integer> calls) {
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Level 3: the standard interfaces in java.util.function ----------

    /** Function<T, R> has R apply(T). Return one that gives a string's length (try a method reference). */
    public Function<String, Integer> lengthOf() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Predicate<T> has boolean test(T). True for numbers below zero. */
    public Predicate<Integer> isNegative() {
        throw new UnsupportedOperationException("TODO");
    }

    /** BiFunction<T, U, R> has R apply(T, U). Adds two numbers: the same thing as Integer::sum in merge. */
    public BiFunction<Integer, Integer, Integer> adder() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Consumer<T> has void accept(T). Each accepted string is added to `out`. */
    public Consumer<String> appendTo(List<String> out) {
        throw new UnsupportedOperationException("TODO");
    }

    /** UnaryOperator<T> is a Function from T to T. "hi" -> "HI!" */
    public UnaryOperator<String> shout() {
        throw new UnsupportedOperationException("TODO");
    }

    // ---------- Level 4: fakes and retries (your BonusClient test, rebuilt) ----------

    /**
     * A fake client (written as a lambda) that counts every call in `attempts` using merge,
     * throws Unavailable for the first `failuresBeforeSuccess` calls for an id,
     * and returns `points` after that.
     */
    public PointsClient flakyClient(Map<String, Integer> attempts, int failuresBeforeSuccess, int points) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * The processor side: call client.pointsFor(id) up to maxTries times.
     * Return the points from the first call that works. If every try throws Unavailable, return -1.
     */
    public int callWithRetry(PointsClient client, String id, int maxTries) {
        throw new UnsupportedOperationException("TODO");
    }

    /**
     * Like RewardProcessor.process: for each id in order, callWithRetry, and keep going even when one fails.
     * Return id -> points (-1 for a failed id), in input order (use LinkedHashMap).
     */
    public Map<String, Integer> processAll(List<String> ids, PointsClient client, int maxTries) {
        throw new UnsupportedOperationException("TODO");
    }
}
