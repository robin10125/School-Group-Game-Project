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
    private boolean pickUpTicketWinCondition;
    private Integer ticketCost;  // null if not purchasable, otherwise the cost in tickets

    /**
     * Constructs a new game object.
     *
     * @param name        the unique name of the object
     * @param description a description of the object
     * @param fixed       {@code true} if the object cannot be moved
     */
    public GameObject(String name, String description, boolean fixed) {
        this(name, description, fixed, null);
    }

    /**
     * Constructs a new game object with ticket cost.
     *
     * @param name        the unique name of the object
     * @param description a description of the object
     * @param fixed       {@code true} if the object cannot be moved
     * @param ticketCost  the cost in tickets (null if not purchasable)
     */
    public GameObject(String name, String description, boolean fixed, Integer ticketCost) {
        this.name = name;
        this.description = description;
        this.fixed = fixed;
        this.ticketCost = ticketCost;
        this.pickUpTicketWinCondition = false;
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
      * Indicates whether this is the object that has the GameEngine.ticketsRequiredToWin condition.
      * If this is true, and this object is picked up by the player, then the game ends.
      *
      * @return true if this is the game winning object, false otherwise.
      */
     public boolean isPickUpTicketWinCondition() {
         return this.pickUpTicketWinCondition;
     }

     /**
      * Sets whether this is the object that has the GameEngine.ticketsRequiredToWin condition.
      * If this is true, and this object is picked up by the player, then the game ends.
      *
      * @param pickUpTicketWinCondition true if this is the game winning object, false otherwise.
      */
     public void setPickUpTicketWinCondition(boolean pickUpTicketWinCondition) {
         this.pickUpTicketWinCondition = pickUpTicketWinCondition;
     }

    /**
     * Returns the ticket cost of this object, or null if it's not purchasable.
     *
     * @return the ticket cost, or null if not purchasable
     */
    public Integer getTicketCost() {
        return ticketCost;
    }

    /**
     * Sets the ticket cost for this object.
     *
     * @param ticketCost the cost in tickets, or null if not purchasable
     */
    public void setTicketCost(Integer ticketCost) {
        this.ticketCost = ticketCost;
    }

    /**
     * Checks if this object is purchasable (has a ticket cost).
     *
     * @return {@code true} if the object has a ticket cost, {@code false} otherwise
     */
    public boolean isPurchasable() {
        return ticketCost != null && ticketCost > 0;
    }
}
