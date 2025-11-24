package adventure.model;

/**
 * File: Selector.java
 * Description: Abstract base class for matching game objects according
 *              to some criterion, such as name or attribute.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**  
 * Selector is used by rules to determine if an object satisifies the conditions of the rule.
 */
public abstract class Selector {

    /**
     * Determines whether this selector matches the given object.
     *
     * @param obj the object to test
     * @return {@code true} if the object matches, {@code false} otherwise
     */
    public abstract boolean matches(GameObject obj);
}
