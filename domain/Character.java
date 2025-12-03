package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * File: Character.java
 * Description: Represents a non-player character that can speak phrases and may want particular game objects.
 * Authors: 
 * Robin Hylands
 * Hassan Dakhil
 * Sahilpreet Chhina
 */
/** 
 * Character stores phrases and wanted items, and can respond to queries with predefined phrases
 * and is used in conversation and trading rules.
 */
public class Character extends GameObject {

    private final List<String> phrases;
    private final List<String> wanted;
    private int dialogueIndex;
    
    /**
     * Constructs a new character.
     *
     * @param phrases 		a mapping from query keys to spoken phrases
     * @param wanted        list of attributes this character wants
     * @param name	 		the name of the character
     * @param description	the description of the character
     */
    public Character(List<String> phrases, List<String> wanted, String name, String description) {
    	super(name, description, true);
    	
    	//init empty list if lists are empty
    	this.phrases = phrases != null ? phrases : new ArrayList<>();
    	this.wanted = wanted != null ? wanted : new ArrayList<>();
    	this.dialogueIndex = 0;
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
}
