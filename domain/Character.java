package domain;

import application.GameEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File: Character.java
 * Description: Represents a non-player character that can speak phrases and may want particular game objects.
 * Authors: 
 * Robin Hylands 
 * 
 */
/** 
 * Character stores phrases and wanted items, and can respond to queries with predefined phrases
 * and is used in conversation and trading rules.
 */
public class Character extends GameObject {

    private final List<String> phrases;
    private final List<String> wanted;
    private int dialogueIndex;
    private final Map<String, Map.Entry<String, Integer>> shopItems;  // Map of item name to cost sub key is Object required name and sub value is Object required quantity.
    /**
     * Constructs a new character.
     *
     * @param phrases 		a mapping from query keys to spoken phrases
     * @param name	 		the name of the character
     * @param description	the description of the character
     */
    public Character(List<String> phrases, List<String> wanted, String name, String description) {
        this(phrases, wanted, name, description, null);
    }

    /**
     * Constructs a new character with shop items.
     *
     * @param phrases 		a mapping from query keys to spoken phrases
     * @param wanted        list of attributes this character wants
     * @param name	 		the name of the character
     * @param description	the description of the character
     * @param shopItems     map of item names to cost (format: "quantity objectName", null if not a shopkeeper)
     */
    public Character(List<String> phrases, List<String> wanted, String name, String description, Map<String, Map.Entry<String, Integer>> shopItems) {
        
    	super(name, description, true);
    	
    	//init empty list if lists are empty
    	this.phrases = phrases != null ? phrases : new ArrayList<>();
    	this.wanted = wanted != null ? wanted : new ArrayList<>();
    	this.dialogueIndex = 0;
    	this.shopItems = shopItems != null ? new HashMap<>(shopItems) : new HashMap<>();
    }

    /**
     * Returns the phrase associated with the given query key.
     *
     * @return the phrase text, or {@code null} if none exists for the key
     */
    public String getPhrase() {
        if (dialogueIndex >= phrases.size()) {
            return super.getName()+ " has nothing more to say.";
        }
    	return phrases.get(dialogueIndex++);
    }
    
    /**
     * Checks if all dialogue phrases have been exhausted.
     *
     * @return true if all phrases have been said, false otherwise
     */
    public boolean isDialogueComplete() {
        return dialogueIndex >= phrases.size();
    }
    
    /**
     * Checks if this character is interested in a specific object based on its attributes.
     */
    public boolean wants(GameObject item) {
        if (item == null) return false;
        
        for (String attributes : getWanted()) {
            if (item.getAttributes().contains(attributes)) {
                return true;
            }
        }
        return false;
    }
    /**
     * Returns the list of attributes this character wants.
     *
     * @return a list of wanted attributes
     */
    public List<String> getWanted() {
        return new ArrayList<>(wanted);
    }

    /**
     * Returns the shop items this character sells (item name to cost).
     *
     * @return a map of item name to cost: sub key is GameObject required name and sub value is GameObject required quantity.
     */
    public Map<String, Map.Entry<String, Integer>> getShopItems() {
        return new HashMap<>(this.shopItems);
    }

    /**
     * Returns the shop items this character sells (item GameObject to cost GameObject).
     *
     * @return a map of item GameObject to cost: sub key is GameObject required GameObject and sub value is GameObject required quantity.
     */
    public Map<GameObject, Map.Entry<GameObject, Integer>> getShopItemsObjects() {
        final Map<GameObject, Map.Entry<GameObject, Integer>> toReturn = new HashMap<>();

        for (Map.Entry<String, Map.Entry<String, Integer>> entry : this.shopItems.entrySet()) {
            final GameObject toPurchaseObject = GameEngine.getInstance().getWorld().getObject(entry.getKey());

            if (toPurchaseObject == null) {
                System.err.println("ERROR: To purchase GameObject: " + entry.getKey() + " not found!");
                continue;
            }

            final Map.Entry<String, Integer> value = entry.getValue();
            final GameObject costObject = GameEngine.getInstance().getWorld().getObject(value.getKey());

            if (costObject == null) {
                System.err.println("ERROR: Cost GameObject: " + value.getKey() + " not found!");
                continue;
            }

            toReturn.put(toPurchaseObject, Map.entry(costObject, value.getValue()));
        }

        return toReturn;
    }

    /**
     * Checks if this character is a shopkeeper (has items for sale).
     *
     * @return true if the character has shop items, false otherwise
     */
    public boolean isShopkeeper() {
        return this.shopItems != null && !this.shopItems.isEmpty();
    }

    /**
     * Gets the cost for a specific item from this character's shop.
     *
     * @param itemName the name of the item
     * @return the cost Map.Entry, (where key is GameObject needed and value is quantity of that object needed), or null if the item is not sold by this character
     */
    public Map.Entry<GameObject, Integer> getItemCost(String itemName) {
        final GameObject gameObject = GameEngine.getInstance().getWorld().getObject(itemName);

        if (gameObject == null) {
            System.err.println("ERROR: Cost GameObject: " + itemName + " not found!");
            return null;
        }

        return this.getItemCost(gameObject);
    }

    /**
     * Gets the cost for a specific item from this character's shop.
     *
     * @param gameObject the GameObject item
     * @return the cost Map.Entry, (where key is GameObject needed and value is quantity of that object needed), or null if the item is not sold by this character
     */
    public Map.Entry<GameObject, Integer> getItemCost(GameObject gameObject) {
        if (!this.shopItems.containsKey(gameObject.getName())) {
            return null;
        }

        final Map.Entry<String, Integer> entry = this.shopItems.get(gameObject.getName());
        final GameObject costObject = GameEngine.getInstance().getWorld().getObject(entry.getKey());

        if (costObject == null) {
            System.err.println("ERROR: Cost GameObject: " + entry.getKey() + " not found!");
            return null;
        }

        return Map.entry(costObject, entry.getValue());
    }
}
