package domain;

import application.GameState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File: Inventory.java
 * Description: Represents the collection of objects currently carried by the player or another character.
 * Authors: 
 * Robin Hylands 
 * Hassan Dakhil
 */

 /**  
 * Inventory implements an inventory acts like a simple container for game objects and supports basic lookup and modification operations.
 * Supports quantities of the same object.
 */
public class Inventory {
    private final Map<GameObject, Integer> items = new HashMap<>(); // Maps GameObject to quantity

    /**
     * Returns all items currently in this inventory.
     *
     * @return a list of items in the inventory (may contain duplicates if quantity > 1)
     */
    public List<GameObject> getItems() {
        List<GameObject> result = new ArrayList<>();
        for (Map.Entry<GameObject, Integer> entry : items.entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /**
     * Gets the quantity of a specific object in the inventory.
     *
     * @param obj the object to check
     * @return the quantity of the object, or 0 if not present
     */
    public int getQuantity(GameObject obj) {
        if (obj == null) {
            return 0;
        }
        return items.getOrDefault(obj, 0);
    }

    /**
     * Gets the quantity of an object by name in the inventory.
     *
     * @param name the name of the object to check
     * @return the quantity of the object, or 0 if not present
     */
    public int getQuantity(String name) {
        GameObject obj = getItemByName(name);
        if (obj == null) {
            return 0;
        }
        return items.getOrDefault(obj, 0);
    }

    /**
     * Checks whether an object with the given name is present
     * in this inventory.
     *
     * @param name the name of the object to search for
     * @return {@code true} if an item with the name exists, {@code false} otherwise
     */
    public boolean contains(String name) {
        return getQuantity(name) > 0;
    }

    /**
     * Checks whether an object is present in this inventory.
     *
     * @param obj the object to check
     * @return {@code true} if the item exists, {@code false} otherwise
     */
    public boolean contains(GameObject obj) {
        return getQuantity(obj) > 0;
    }

    /**
     * Adds an object to the inventory (increments quantity by 1).
     *
     * @param obj the object to add
     */
    public void add(GameObject obj) {
        add(obj, 1);
    }

    /**
     * Adds a quantity of an object to the inventory.
     *
     * @param obj the object to add
     * @param quantity the quantity to add
     */
    public void add(GameObject obj, int quantity) {
        if (obj == null || quantity <= 0) {
            return;
        }

        items.put(obj, items.getOrDefault(obj, 0) + quantity);
    }

    /**
     * Removes an object from the inventory (decrements quantity by 1).
     *
     * @param obj the object to remove
     */
    public void remove(GameObject obj) {
        remove(obj, 1);
    }

    /**
     * Removes a quantity of an object from the inventory.
     *
     * @param obj the object to remove
     * @param quantity the quantity to remove
     */
    public void remove(GameObject obj, int quantity) {
        if (obj == null || quantity <= 0) {
            return;
        }

        int currentQuantity = items.getOrDefault(obj, 0);
        if (currentQuantity <= quantity) {
            items.remove(obj);
        } else {
            items.put(obj, currentQuantity - quantity);
        }
    }

    /**
     * Retrieves an item from the inventory by name.
     *
     * @param name the name of the item to retrieve
     * @return the GameObject with the given name, or null if not found
     */
    public GameObject getItemByName(String name) {
        for (GameObject obj : items.keySet()) {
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
     * @return a formatted string listing all items in the inventory with quantities
     */
    public String listItemsForDisplay() {
        if (this.items.isEmpty()) {
            return "Nothing.";
        }

        StringBuilder toReturn = new StringBuilder();

        for (Map.Entry<GameObject, Integer> entry : items.entrySet()) {
            GameObject obj = entry.getKey();
            int quantity = entry.getValue();
            if (quantity > 1) {
                toReturn.append("- ").append(obj.getName()).append(" (x").append(quantity).append(")\n");
            } else {
                toReturn.append("- ").append(obj.getName()).append("\n");
            }
        }

        return toReturn.toString();
    }
}
