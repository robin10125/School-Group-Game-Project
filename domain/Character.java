package domain;

import java.util.ArrayList;
import java.util.List;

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

    private List<String> phrases;
    private List<String> wanted;
    private int dialogueIndex;
    /**
     * Constructs a new character.
     *
     * @param phrases 		a mapping from query keys to spoken phrases
     * @param name	 		the name of the character
     * @param description	the description of the character
     */
    public Character(List<String> phrases, List<String> wanted, String name, String description) {
        
    	super(name, description, null, true);
    	
    	//init empty list if lists are empty
    	this.phrases = phrases != null ? phrases : new ArrayList<>();
    	this.wanted = wanted != null ? wanted : new ArrayList<>();
    	this.dialogueIndex = 0;
    }

    /**
     * Returns the phrase associated with the given query key.
     *
     * @param query the key that identifies a particular phrase
     * @return the phrase text, or {@code null} if none exists for the key
     */
    public String getPhrase() {
        if (dialogueIndex >= phrases.size()) {
        	String response = super.getName()+ " has nothing more to say.";
        	return response;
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

    
}
