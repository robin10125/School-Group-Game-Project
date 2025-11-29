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
    private List<GameObject> wanted = new ArrayList<>();
    private int dialogueIndex;
    /**
     * Constructs a new character.
     *
     * @param phrases 		a mapping from query keys to spoken phrases
     * @param name	 		the name of the character
     * @param description	the description of the character
     */
    public Character(List<String> phrases, String name, String description) {
        
    	super(name, description, null, true);
    	this.phrases = phrases;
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
     * Returns the list of game objects this character wants.
     *
     * @return a list of wanted objects
     */
    public List<GameObject> getWanted() {
        return new ArrayList<>(wanted);
    }

    /**
     * Adds an object to this character's wanted list.
     *
     * @param obj the object to add
     */
    public void addWanted(GameObject obj) {
        if (obj != null && !wanted.contains(obj)) {
            wanted.add(obj);
        }
    }
}
