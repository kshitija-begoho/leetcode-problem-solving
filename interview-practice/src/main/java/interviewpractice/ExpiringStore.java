package interviewpractice;

import java.util.List;
import java.util.Optional;

/**
 * Store string values by string key. Timestamps are supplied by the caller and are nondecreasing
 * across calls on each instance. Keys, values, and prefixes are non-null.
 *
 * <p>Level 1. {@code put} creates or replaces a value without an expiry. {@code get} returns
 * the value or an empty optional. {@code delete} returns true only when a live key is removed.
 *
 * <p>Level 2. {@code putWithTtl} creates or replaces a value that expires at
 * {@code timestamp + ttl}, including at that exact timestamp. TTLs are positive and the sum
 * fits in a long. Expired values behave like missing keys. A later {@code put} clears any expiry.
 *
 * <p>Level 3. {@code scan} returns the live keys that start with the given prefix in ascending
 * string order. An empty prefix matches every live key. {@code compareAndSet} replaces a live
 * value only if it equals {@code expectedValue}. It returns whether the replacement happened
 * and preserves the original expiry.
 */
public class ExpiringStore {

    public void put(long timestamp, String key, String value) {
        throw new UnsupportedOperationException();
    }

    public Optional<String> get(long timestamp, String key) {
        throw new UnsupportedOperationException();
    }

    public boolean delete(long timestamp, String key) {
        throw new UnsupportedOperationException();
    }

    public void putWithTtl(long timestamp, String key, String value, long ttl) {
        throw new UnsupportedOperationException();
    }

    public List<String> scan(long timestamp, String prefix) {
        throw new UnsupportedOperationException();
    }

    public boolean compareAndSet(long timestamp, String key, String expectedValue, String newValue) {
        throw new UnsupportedOperationException();
    }
}
