package interviewpractice;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpiringStoreTest {

    private final ExpiringStore store = new ExpiringStore();

    @Test
    void level1_missingKeysAndRepeatedDeletes() {
        assertEquals(Optional.empty(), store.get(0, "key"));
        assertFalse(store.delete(1, "key"));
        store.put(2, "key", "value");
        assertTrue(store.delete(3, "key"));
        assertFalse(store.delete(4, "key"));
        assertEquals(Optional.empty(), store.get(5, "key"));
    }

    @Test
    void level1_overwritingOneKeyKeepsOtherKeys() {
        store.put(0, "first", "old");
        store.put(0, "second", "other");
        store.put(1, "first", "new");
        assertEquals(Optional.of("new"), store.get(1, "first"));
        assertEquals(Optional.of("other"), store.get(1, "second"));
    }

    @Test
    void level2_expiresAtTheExactDeadline() {
        store.putWithTtl(10, "short", "value", 5);
        assertEquals(Optional.of("value"), store.get(14, "short"));
        assertFalse(store.delete(15, "short"));
        assertEquals(Optional.empty(), store.get(15, "short"));
    }

    @Test
    void level2_replacingAValueUsesTheNewExpiryPolicy() {
        store.put(1, "key", "original");
        store.putWithTtl(2, "key", "short", 4);
        store.putWithTtl(4, "key", "longer", 10);
        assertEquals(Optional.of("longer"), store.get(6, "key"));
        store.put(10, "key", "permanent");
        assertEquals(Optional.of("permanent"), store.get(14, "key"));
    }

    @Test
    void level3_scansOnlyMatchingLiveKeysInOrder() {
        store.put(0, "team-z", "second");
        store.putWithTtl(0, "team-expired", "old", 2);
        store.put(1, "team-a", "first");
        store.put(1, "other", "another");
        assertEquals(List.of("team-a", "team-z"), store.scan(2, "team-"));
        assertEquals(List.of("other", "team-a", "team-z"), store.scan(2, ""));
        assertEquals(List.of(), store.scan(2, "missing"));
    }

    @Test
    void level3_conditionalUpdatePreservesExpiryAndNeverRevivesAKey() {
        store.putWithTtl(10, "key", "initial", 5);
        assertFalse(store.compareAndSet(11, "key", "wrong", "changed"));
        assertTrue(store.compareAndSet(12, "key", "initial", "new"));
        assertEquals(Optional.of("new"), store.get(14, "key"));
        assertFalse(store.compareAndSet(15, "key", "new", "revived"));
        assertEquals(Optional.empty(), store.get(15, "key"));
    }
}
