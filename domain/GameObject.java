package domain;

import java.util.ArrayList;
import java.util.List;

/**
 * File: GameObject.java
 * Description: Represents an interactive object in the game, which may have attributes and may contain other game objects.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**  
 * GameObjects implements objects taht can be placed in locations, carried in inventories, or
 * contained inside other game objects.
 */
public class GameObject {
    private final String name;
    private final String description;
    private final List<String> attributes = new ArrayList<>();
    private final List<GameObject> contained = new ArrayList<>();
    private final boolean fixed;
    private boolean winOnPickup = false;
    private boolean winOnPurchase = false;
    private String requiresObjectName = null;
    private Integer requiresMinCount = null;

    /**
     * Constructs a new game object.
     *
     * @param name        the unique name of the object
     * @param description a description of the object
     * @param fixed       {@code true} if the object cannot be moved
     */
    public GameObject(String name, String description, boolean fixed) {
        this.name = name;
        this.description = description;
        this.fixed = fixed;
    }

    /**
     * Returns the name of this game object.
     *
     * @return the object name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description of this game object.
     *
     * @return a descriptive string
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the list of attributes associated with this object.
     *
     * @return a list of attribute strings
     */
    public List<String> getAttributes() {
        return new ArrayList<>(attributes);
    }

    /**
     * Adds an attribute to this object.
     *
     * @param attribute the attribute string to add
     */
    public void addAttribute(String attribute) {
        if (attribute != null && !attributes.contains(attribute)) {
            attributes.add(attribute);
        }
    }

    /**
     * Returns the list of objects contained inside this object.
     *
     * @return a list of contained game objects
     */
    public List<GameObject> getContained() {
        return new ArrayList<>(contained);
    }

    /**
     * Adds a game object as a contained object.
     *
     * @param obj the object to add
     */
    public void addContained(GameObject obj) {
        if (obj != null && !contained.contains(obj)) {
            contained.add(obj);
        }
    }

    /**
     * Removes a game object from the contained list.
     *
     * @param obj the object to remove
     */
    public void removeContained(GameObject obj) {
        contained.remove(obj);
    }

    /**
     * Indicates whether this object is fixed in place.
     *
     * @return {@code true} if this object cannot be moved, {@code false} otherwise
     */
    public boolean isFixed() {
        return fixed;
    }

    /**
     * Indicates whether this object can be picked up.
     *
     * @return {@code true} if this object is pickable, {@code false} otherwise
     */
    public boolean isPickable() {
        return !fixed;
    }

    /**
     * Checks if picking up this object should end the game.
     *
     * @return true if picking up this object ends the game, false otherwise
     */
    public boolean isWinOnPickup() {
        return winOnPickup;
    }
     /**
      * Checks if purchasing this object should end the game.
      *
      * @return true if picking up this object ends the game, false otherwise
      */
     public boolean isWinOnPurchase() {
         return winOnPurchase;
     }

    /**
     * Sets whether picking up this object should end the game.
     *
     * @param winOnPickup true if picking up this object should end the game, false otherwise
     */
    public void setWinOnPickup(boolean winOnPickup) {
        this.winOnPickup = winOnPickup;
    }

     /**
      * Sets whether purchasing this object should end the game.
      *
      * @param winOnPurchase true if purchasing this object should end the game, false otherwise
      */
     public void setWinOnPurchase(boolean winOnPurchase) {
         this.winOnPurchase = winOnPurchase;
     }

    /**
     * Gets the name of the object required to pick up this object.
     *
     * @return the required object name, or null if no requirement
     */
    public String getRequiresObjectName() {
        return requiresObjectName;
    }

    /**
     * Sets the name of the object required to pick up this object.
     *
     * @param requiresObjectName the required object name, or null if no requirement
     */
    public void setRequiresObjectName(String requiresObjectName) {
        this.requiresObjectName = requiresObjectName;
    }

    /**
     * Gets the minimum quantity of the required object needed.
     *
     * @return the minimum count, or null if no requirement
     */
    public Integer getRequiresMinCount() {
        return requiresMinCount;
    }

    /**
     * Sets the minimum quantity of the required object needed.
     *
     * @param requiresMinCount the minimum count, or null if no requirement
     */
    public void setRequiresMinCount(Integer requiresMinCount) {
        this.requiresMinCount = requiresMinCount;
    }

    /**
     * Checks if this object has pickup requirements.
     *
     * @return true if requirements are set, false otherwise
     */
    public boolean hasRequirements() {
        return requiresObjectName != null && requiresMinCount != null;
    }
}
