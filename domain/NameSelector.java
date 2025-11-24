package adventure.model;

/**
 * File: NameSelector.java
 * Description: Selector implementation that matches game objects
 *              based on their name.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**  
 * [specific description of NameSelector function]
 */
public class NameSelector extends Selector {

    private String name;

    /**
     * Constructs a new name selector.
     *
     * @param name the name that objects must have to match
     */
    public NameSelector(String name) {
        this.name = name;
    }

    /**
     * Returns the name this selector is looking for.
     *
     * @return the target name
     */
    public String getName() {
        return name;
    }

    /**
     * Determines whether the given object has the required name.
     *
     * @param obj the object to test
     * @return {@code true} if the object's name matches, {@code false} otherwise
     */
    @Override
    public boolean matches(GameObject obj) {
        return obj != null && obj.getName().equalsIgnoreCase(name);
    }
}
