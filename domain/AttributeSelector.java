package adventure.model;

/**
 * File: AttributeSelector.java
 * Description: Selector implementation that matches game objects based on the presence of a particular attribute.
 * Authors: 
 * Robin Hylands 
 */
 
/** 
 * AttributeSelector [specific description]
 */
public class AttributeSelector extends Selector {

    private String attribute;

    /**
     * Constructs a new attribute selector.
     *
     * @param attribute the attribute that matching objects must have
     */
    public AttributeSelector(String attribute) {
        this.attribute = attribute;
    }

    /**
     * Returns the attribute this selector requires.
     *
     * @return the required attribute string
     */
    public String getAttribute() {
        return attribute;
    }

    /**
     * Determines whether the given object has the required attribute.
     *
     * @param obj the object to test
     * @return {@code true} if the object's attributes contain the required one,
     *         {@code false} otherwise
     */
    @Override
    public boolean matches(GameObject obj) {
        return obj != null && obj.getAttributes().contains(attribute);
    }
}

