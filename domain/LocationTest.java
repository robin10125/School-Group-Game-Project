package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Location class.
 * These tests verify correct initialization, object management,
 * connection handling, character retrieval, and item requirements.
 * Author: Sahilpreet Chhina
 */
public class LocationTest {

    /**
     * Ensures the constructor correctly sets the basic fields
     * and starting location flag.
     */
    @Test
    void constructorSetsBasicFieldsAndFlags() {
        Location loc = new Location(
                "Market",
                "Busy market square.",
                "market.png",
                true,
                false
        );

        assertEquals("Market", loc.getName());
        assertEquals("Busy market square.", loc.getDescription());
        assertEquals("market.png", loc.getImagePath());
        assertTrue(loc.isStarting());
    }

    /**
     * Tests that objects can be added to and removed from the location's
     * object list.
     */
    @Test
    void addAndRemoveObjectsUpdateObjectList() {
        Location loc = new Location("Room", "Empty room.", "room.png", false, false);
        GameObject key = new GameObject("Key", "A small key.", false);

        loc.addObject(key, 1);
        assertTrue(loc.getObjects().contains(key));

        loc.removeObject(key);
        assertFalse(loc.getObjects().contains(key));
    }

    /**
     * Verifies that connections added to a location can be retrieved using
     * their command label and that destination links are correct.
     */
    @Test
    void addConnectionAndFindByLabel() {
        Location loc = new Location("Room", "Empty room.", "room.png", false, false);
        Location hallway = new Location("Hallway", "Long hallway.", "hall.png", false, false);

        Connection door = new Connection("Door", "Door to hallway", "Hallway", "north");
        door.setDestination(hallway);

        loc.addConnection(door);

        Connection fromGet = loc.getConnection("north");
        assertNotNull(fromGet);
        assertEquals("Door", fromGet.getName());
        assertSame(hallway, fromGet.getDestination());
    }

    /**
     * Ensures that characters can be added to a location and retrieved by name.
     */
    @Test
    void addAndGetCharacter() {
        Location loc = new Location("Room", "Empty room.", "room.png", false, false);

        Character npc = new Character(
                java.util.List.of("Hello!"),
                java.util.List.of("Gem"),
                "Merchant",
                "Friendly trader."
        );

        loc.addCharacter(npc);

        assertTrue(loc.getCharacters().contains(npc));
        assertSame(npc, loc.getCharacter("Merchant"));
    }

    /**
     * Tests the setter/getter for checking if a location requires a specific
     * item before the player can enter it.
     */
    @Test
    void requiresItemSetterAndGetterWork() {
        Location loc = new Location("VIP Area", "Restricted zone.", "vip.png", false, false);

        assertNull(loc.getRequiresItem());

        loc.setRequiresItem("VIP Pass");
        assertEquals("VIP Pass", loc.getRequiresItem());
    }
}
