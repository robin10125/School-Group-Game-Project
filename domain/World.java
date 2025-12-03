package domain;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * File: World.java
 * Description: Represents the game world, with all locations and game objects that appear in the world.
 * Authors: 
 * Robin Hylands
 * Hassan Dakhil
 * 
 */

/**
 * Class world is responsible for storing and retrieving locations and objects by name.
 */
public class World {

    /** All locations in the world, indexed by their name. */
    private Map<String, Location> locations = new HashMap<>();

    /** All game objects in the world, indexed by their name. */
    private Map<String, GameObject> objects = new HashMap<>();

    /**
     * Retrieves the location with the given name.
     *
     * @param name the unique name of the location
     * @return the corresponding Location, or null if none exists
     */
    public Location getLocation(String name) {
        return locations.get(name);
    }

    /**
     * Retrieves the game object with the given name.
     *
     * @param name the unique name of the game object
     * @return the corresponding GameObject, or null if none exists
     */
    public GameObject getObject(String name) {
        return objects.get(name);
    }

    /**
     * Retrieves list of objects in this world.
     *
     * @return an array list of objects.
     */
    public List<GameObject> getObjects() {
        return new ArrayList<>(this.objects.values());
    }

    /**
     * Retrieves list of locations in this world.
     *
     * @return an array list of locations.
     */
    public List<Location> getLocations() {
    	return new ArrayList<>(locations.values());
    }

    /**
     * Adds a location to the world.
     *
     * @param location the location to add
     */
    public void addLocation(Location location) {
        if (location != null) {
            locations.put(location.getName(), location);
        }
    }

    /**
     * Adds a game object to the world.
     *
     * @param obj the game object to add
     */
    public void addObject(GameObject obj) {
        if (obj != null) {
            objects.put(obj.getName(), obj);
        }
    }
}