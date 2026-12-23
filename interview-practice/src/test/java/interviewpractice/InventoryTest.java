package interviewpractice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryTest {

    private final Inventory inventory = new Inventory();

    @Test
    void level1_addsRepeatedStockAndRemovesExactQuantity() {
        assertEquals(0, inventory.available("mug"));
        assertEquals(2, inventory.add("mug", 2));
        assertEquals(5, inventory.add("mug", 3));
        assertTrue(inventory.remove("mug", 5));
        assertEquals(0, inventory.available("mug"));
    }

    @Test
    void level1_rejectedRemovalKeepsCountsIntact() {
        inventory.add("mug", 2);
        inventory.add("pen", 3);
        assertFalse(inventory.remove("unknown", 1));
        assertFalse(inventory.remove("mug", 3));
        assertTrue(inventory.remove("mug", 1));
        assertEquals(1, inventory.available("mug"));
        assertEquals(3, inventory.available("pen"));
    }

    @Test
    void level2_sortsByQuantityThenSku() {
        inventory.add("pen", 3);
        inventory.add("mug", 3);
        inventory.add("bag", 8);
        assertEquals(List.of("bag", "mug"), inventory.topAvailable(2));
        assertEquals(List.of("bag", "mug", "pen"), inventory.topAvailable(10));
    }

    @Test
    void level2_excludesItemsWithNoAvailableStock() {
        inventory.add("mug", 2);
        inventory.add("pen", 1);
        inventory.remove("mug", 2);
        assertEquals(List.of("pen"), inventory.topAvailable(5));
        assertEquals(List.of(), inventory.topAvailable(0));
    }

    @Test
    void level3_reservingStockUpdatesRankAndCancelRestoresItOnce() {
        inventory.add("mug", 5);
        inventory.add("pen", 3);
        assertTrue(inventory.reserve("r1", "mug", 5));
        assertFalse(inventory.remove("mug", 1));
        assertEquals(List.of("pen"), inventory.topAvailable(2));
        assertTrue(inventory.cancelReservation("r1"));
        assertFalse(inventory.cancelReservation("r1"));
        assertEquals(5, inventory.available("mug"));
        assertEquals(List.of("mug", "pen"), inventory.topAvailable(2));
    }

    @Test
    void level3_duplicateAndInsufficientReservationsLeaveStateIntact() {
        inventory.add("pen", 2);
        assertFalse(inventory.reserve("r1", "pen", 3));
        assertTrue(inventory.reserve("r1", "pen", 1));
        assertFalse(inventory.reserve("r1", "pen", 1));
        assertEquals(1, inventory.available("pen"));
        assertTrue(inventory.cancelReservation("r1"));
        assertTrue(inventory.reserve("r1", "pen", 2));
    }
}
