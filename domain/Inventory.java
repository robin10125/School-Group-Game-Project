package domain;

import application.GameState;

import java.util.ArrayList;
import java.util.List;

/**
 * File: Inventory.java
 * Description: Represents the collection of objects currently carried by the player or another character.
 * Authors: 
 * Robin Hylands 
 * 
 */

 /**  
 * Inventory implements an inventory acts like a simple container for game objects and supports basic lookup and modification operations.
 */
public class Inventory {
    private final GameState gameState;
    private final List<GameObject> items = new ArrayList<>();

    public Inventory(GameState gameState) {
        this.gameState = gameState;
    }

    /**
     * Returns all items currently in this inventory.
     *
     * @return a list of items in the inventory
     */
    public List<GameObject> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Checks whether an object with the given name is present
     * in this inventory.
     *
     * @param name the name of the object to search for
     * @return {@code true} if an item with the name exists, {@code false} otherwise
     */
    public boolean contains(String name) {
        for (GameObject obj : items) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds an object to the inventory.
     *
     * @param obj the object to add
     */
    public void add(GameObject obj) {
        if (obj == null) {
            return;
        }

        if (obj.getName().contains(" Tickets")) {
            try {
                int amount = Integer.parseInt(obj.getName().replace(" Tickets", ""));

                this.gameState.setTickets(this.gameState.getTickets() + amount);
            // Name didn't contain a number, so just add the object to player's inventory.
            } catch (NumberFormatException _) {}
        }

        if (!this.items.contains(obj)) {
            this.items.add(obj);
        }
    }

    /**
     * Removes an object from the inventory.
     *
     * @param obj the object to remove
     */
    public void remove(GameObject obj) {
        items.remove(obj);
    }

    /**
     * Retrieves an item from the inventory by name.
     *
     * @param name the name of the item to retrieve
     * @return the GameObject with the given name, or null if not found
     */
    public GameObject getItemByName(String name) {
        for (GameObject obj : this.items) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }

        return null;
    }

    /**
     * Lists items in the inventory for display purposes.
     * If the items list is empty, then return "Nothing".
     *
     * @return a formatted string listing all items in the inventory
     */
    public String listItemsForDisplay() {
        if (this.items.isEmpty()) {
            return "Nothing.";
        }

        StringBuilder toReturn = new StringBuilder();

        for (GameObject obj : items) {
            toReturn.append("- ").append(obj.getName()).append("\n");
        }

        return toReturn.toString();
    }
}
