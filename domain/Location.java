package domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File: Location.java
 * Description: Represents a specific place in the game world that can contain objects and be visited by the player.
 * Authors: 
 * Robin Hylands 
 * 
 */
 /**  
 * Location implements a location with a name, a textual description, an image path, and flags
 * indicating whether it is the starting or ending location of the game.
 */
public class Location {

    private String name;
    private String description;
    private String imagePath;
    private boolean starting;
    private boolean ending;
    private boolean winOnEnter = false;
    private boolean lockExits = false;
    private boolean requiresDoorFixed = false;
    private Map<GameObject, Integer> objects = new HashMap<>();
    private List<Connection> connections = new ArrayList<>();
    private List<Character> characters = new ArrayList<>();

    /**
     * Default constructor for frameworks and serialization.
     */
    public Location() {
    }

    /**
     * Constructs a new location with the given properties.
     *
     * @param name        the unique name of the location
     * @param description a short description shown to the player
     * @param imagePath   a path to an image representing this location
     * @param starting    {@code true} if this is the starting location
     * @param ending      {@code true} if this is the ending location
     */
    public Location(String name, String description, String imagePath,
                    boolean starting, boolean ending) {
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
        this.starting = starting;
        this.ending = ending;
    }

    /**
     * Returns the name of this location.
     *
     * @return the location name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description of this location.
     *
     * @return a descriptive string
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the path to the image associated with this location.
     *
     * @return the image path, or {@code null} if none is set
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Indicates whether this location is the starting location.
     *
     * @return {@code true} if this is the starting location, {@code false} otherwise
     */
    public boolean isStarting() {
        return starting;
    }

    /**
     * Indicates whether this location is the ending location.
     *
     * @return {@code true} if this is the ending location, {@code false} otherwise
     */
    public boolean isEnding() {
        return ending;
    }

    /**
     * Gets an object in the location by name.
     *
     * @param name the object name to check for
     * @return {@code true} if the object is contained here, {@code false} otherwise
     */
    public GameObject getObject(String name) {
        for (GameObject obj : objects.keySet()) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        return null;
    }
    
    /**
     * Checks whether this location currently contains the given connection.
     *
     * @param label the object to check for
     * @return {@code true} if the connection is contained here, {@code false} otherwise
     */
    public Connection getConnection(String label) {
        for (Connection c : connections) {
            if (c.getLabel().equalsIgnoreCase(label)) {
                return c;
            }
        }
        return null; // Or handle as "You can't go that way."
    }
    
    /**
     * Checks whether this location currently contains the given connection.
     *
     * @param name the name of the character
     * @return the character object with the given name
     */
    public Character getCharacter(String name) {
        for (Character c : characters) {
            if (c.getName().equalsIgnoreCase(name)) {
                return c;
            }
        }
        return null;
    }

     /**
      * Adds a game object to this location.
      *
      * @param obj the object to add
      * @param amount the quantity to add
      */
     public void addObject(GameObject obj, int amount) {
         if (obj != null && !objects.containsKey(obj)) {
             objects.put(obj, amount);
         }
     }

    /**
     * Removes a game object from this location.
     *
     * @param obj the object to remove
     */
    public void removeObject(GameObject obj) {
        objects.remove(obj);
    }

    /**
     * Returns an immutable view of the objects currently at this location.
     *
     * @return a list of objects at this location
     */
    public List<GameObject> getObjects() {
        return new ArrayList<>(objects.keySet()); // TODO: Implement a hashmap option for quantities
    }
    
    /**
     * Returns an immutable view of the connections currently at this location.
     *
     * @return a list of objects at this location
     */
    public List<Connection> getConnections() {
        return new ArrayList<>(connections);
    }
    
    /**
     * Returns an immutable view of the characters currently at this location.
     *
     * @return a list of objects at this location
     */
    public List<Character> getCharacters() {
        return new ArrayList<>(characters);
    }
    
    /**
     * Adds a new connection to the {@link Location}
     * 
     * @param connection the connection to be added
     */
    public void addConnection(Connection connection) {
        if (connection != null) {
            this.connections.add(connection);
        }
    }
    
    /**
     * Adds a new character to the {@link Location}
     * 
     * @param character the character to be added
     */
    public void addCharacter(Character character) {
        if (character != null) {
            this.characters.add(character);
        }
    }
    
    /**
     * Removes a character from this location.
     * @param character the character to remove
     */
    public void removeCharacter(Character character) {
        characters.remove(character);
    }

    /**
     * Removes a connection from this location.
     * @param connection the connection to remove
     */
    public void removeConnection(Connection connection) {
        connections.remove(connection);
    }

    /**
     * Indicates whether exits from this location should be locked (prevented from leaving).
     *
     * @return {@code true} if exits are locked, {@code false} otherwise
     */
    public boolean isLockExits() {
        return lockExits;
    }

    /**
     * Sets whether exits from this location should be locked.
     *
     * @param lockExits {@code true} to lock exits, {@code false} otherwise
     */
    public void setLockExits(boolean lockExits) {
        this.lockExits = lockExits;
    }

    /**
     * Indicates whether this location requires a door to be fixed before exits are accessible.
     *
     * @return {@code true} if door must be fixed, {@code false} otherwise
     */
    public boolean isRequiresDoorFixed() {
        return requiresDoorFixed;
    }

    /**
     * Sets whether this location requires a door to be fixed.
     *
     * @param requiresDoorFixed {@code true} if door must be fixed, {@code false} otherwise
     */
    public void setRequiresDoorFixed(boolean requiresDoorFixed) {
        this.requiresDoorFixed = requiresDoorFixed;
    }

    /**
     * Indicates whether entering this location should end the game.
     *
     * @return true if entering this location ends the game, false otherwise
     */
    public boolean isWinOnEnter() {
        return winOnEnter;
    }

    /**
     * Sets whether entering this location should end the game.
     *
     * @param winOnEnter true if entering this location should end the game, false otherwise
     */
    public void setWinOnEnter(boolean winOnEnter) {
        this.winOnEnter = winOnEnter;
    }
    
    
}
