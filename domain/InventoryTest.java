package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Inventory class.
 * These tests verify quantity tracking, adding/removing items,
 * containment checks, and display formatting.
 * Author: Sahilpreet Chhina
 */
public class InventoryTest {

    /**
     * Helper method that creates a simple Rope Coil GameObject.
     */
    private GameObject makeRope() {
        return new GameObject("Rope Coil", "A sturdy rope.", false);
    }

    /**
     * Helper method that creates a simple Key GameObject.
     */
    private GameObject makeKey() {
        return new GameObject("Key", "A small metal key.", false);
    }

    /**
     * Verifies that adding a single item correctly sets its quantity to 1
     * and that it is detectable by both name and object reference.
     */
    @Test
    void addSingleItemGivesQuantityOne() {
        Inventory inventory = new Inventory();
        GameObject rope = makeRope();

        inventory.add(rope);

        assertEquals(1, inventory.getQuantity("Rope Coil"));
        assertTrue(inventory.contains("Rope Coil"));
        assertTrue(inventory.contains(rope));
    }

    /**
     * Ensures that adding the same object twice results in the correct
     * quantity count being incremented to two.
     */
    @Test
    void addingSameItemTwiceIncreasesQuantityToTwo() {
        Inventory inventory = new Inventory();
        GameObject rope = makeRope();

        inventory.add(rope);
        inventory.add(rope);

        assertEquals(2, inventory.getQuantity("Rope Coil"));
    }

    /**
     * Tests that removing an item decreases its quantity and that the item
     * is fully removed once quantity reaches zero.
     */
    @Test
    void removeItemDecreasesQuantityAndEventuallyRemoves() {
        Inventory inventory = new Inventory();
        GameObject rope = makeRope();

        inventory.add(rope);
        inventory.add(rope);   // quantity = 2

        inventory.remove(rope);    // quantity becomes 1
        assertEquals(1, inventory.getQuantity("Rope Coil"));

        inventory.remove(rope);    // quantity becomes 0
        assertEquals(0, inventory.getQuantity("Rope Coil"));
        assertFalse(inventory.contains("Rope Coil"));
    }

    /**
     * Verifies that listItemsForDisplay() includes both object names and
     * their quantities using the correct formatting conventions.
     */
    @Test
    void listItemsForDisplayShowsNamesAndQuantities() {
        Inventory inventory = new Inventory();
        GameObject rope = makeRope();
        GameObject key = makeKey();

        inventory.add(rope);
        inventory.add(rope);   // Rope x2
        inventory.add(key);    // Key x1

        String display = inventory.listItemsForDisplay();

        assertTrue(display.contains("Rope Coil (x2)"));
        assertTrue(display.contains("Key"));
    }
}
