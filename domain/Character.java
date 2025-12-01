package domain;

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
    private final Map<String, Integer> shopItems;  // Map of item name to ticket cost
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
     * @param shopItems     map of item names to ticket costs (null if not a shopkeeper)
     */
    public Character(List<String> phrases, List<String> wanted, String name, String description, Map<String, Integer> shopItems) {
        
    	super(name, description, null, true);
    	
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
     * Returns the shop items this character sells (item name to ticket cost).
     *
     * @return a map of item names to ticket costs
     */
    public Map<String, Integer> getShopItems() {
        return this.shopItems;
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
     * Gets the ticket cost for a specific item from this character's shop.
     *
     * @param itemName the name of the item
     * @return the ticket cost, or null if the item is not sold by this character
     */
    public Integer getItemCost(String itemName) {
        return shopItems.get(itemName);
    }
    
}
