package domain;

import java.util.ArrayList;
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

    private Map<String, String> phrases;
    private List<GameObject> wanted = new ArrayList<>();

    /**
     * Constructs a new character.
     *
     * @param phrases 		a mapping from query keys to spoken phrases
     * @param name	 		the name of the character
     * @param description	the description of the character
     */
    public Character(Map<String, String> phrases, String name, String description) {
        
    	super(name, description, null, true);
    	this.phrases = phrases;
    }

    /**
     * Returns the phrase associated with the given query key.
     *
     * @param query the key that identifies a particular phrase
     * @return the phrase text, or {@code null} if none exists for the key
     */
    public String getPhrase(String query) {
        return phrases.get(query);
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
