package domain;

/**
 * File: NameSelector.java
 * Description: Selector implementation that matches game objects based on their name.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**  
 * NameSelector matches a GameObject based solely on its name. It is used by rules to identify objects
  * that must have an exact name match for the rule to apply.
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
