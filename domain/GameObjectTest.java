package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the GameObject class.
 * These tests verify correct initialization, attribute handling,
 * containment logic, and requirement flag behaviour.
 * Author: Sahilpreet Chhina
 */
public class GameObjectTest {

    /**
     * Ensures the constructor correctly sets the name, description,
     * and fixed or movable status of a GameObject.
     */
    @Test
    void constructorSetsNameDescriptionAndFixedFlag() {
        GameObject rock = new GameObject("Rock", "A heavy rock.", true);

        assertEquals("Rock", rock.getName());
        assertEquals("A heavy rock.", rock.getDescription());
        assertTrue(rock.isFixed());
    }

    /**
     * Tests that attributes added to a GameObject are properly stored
     * and retrievable through getAttributes().
     */
    @Test
    void addAttributeStoresAttributeOnObject() {
        GameObject sword = new GameObject("Sword", "Sharp blade.", false);

        sword.addAttribute("sharp");
        sword.addAttribute("metal");

        assertTrue(sword.getAttributes().contains("sharp"));
        assertTrue(sword.getAttributes().contains("metal"));
    }

    /**
     * Verifies that adding and removing contained objects updates
     * the contained object list correctly.
     */
    @Test
    void addAndRemoveContainedObjectsModifyContainedList() {
        GameObject chest = new GameObject("Chest", "Wooden chest.", false);
        GameObject gem = new GameObject("Gem", "Shiny gem.", false);

        chest.addContained(gem);
        assertTrue(chest.getContained().contains(gem));

        chest.removeContained(gem);
        assertFalse(chest.getContained().contains(gem));
    }

    /**
     * Tests the requirement checking logic and makes sure that
     * hasRequirements() only returns true when both the required
     * object name and minimum quantity are set.
     */
    @Test
    void hasRequirementsTrueOnlyWhenBothValuesSet() {
        GameObject door = new GameObject("Door", "Locked door.", true);

        assertFalse(door.hasRequirements());

        // Only object name provided
        door.setRequiresObjectName("Key");
        assertFalse(door.hasRequirements());

        // If both values are set the requirements are satisfied
        door.setRequiresMinCount(1);
        assertTrue(door.hasRequirements());
    }
}
