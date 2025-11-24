package adventure.engine;

import adventure.model.*;
import java.util.*;

/**
 * File: WorldFactory.java
 * Description:
 *     Responsible for loading world data, constructing all domain-layer
 *     objects, and returning a fully initialized World instance.
 * Authors: 
 * Robin Hylands 
 * 
 * Responsibilities:
 *     - Parse world files
 *     - Build locations, objects, rules, starting inventory
 *     - Return a ready-to-use World and additional configuration fields
 */
public class WorldFactory {

    private List<UseRule> useRules = new ArrayList<>();
    private List<GetRule> giveRules = new ArrayList<>();
    private String startLocationName;
    private List<String> startingInventory = new ArrayList<>();
    private Integer turnLimit;
    private String startMessage;

    /**
     * Loads world data from a file and constructs a World.
     *
     * @param filePath path to the world definition file
     * @return a World object initialized with locations and game objects
     */
    public World buildFromFile(String filePath) {
        // TODO: implement real file parsing
        World world = new World();
        return world;
    }

    /**
     * Returns all use rules defined in the world.
     *
     * @return list of UseRule
     */
    public List<UseRule> getUseRules() {
        return new ArrayList<>(useRules);
    }

    /**
     * Returns all give rules defined in the world.
     *
     * @return list of GetRule
     */
    public List<GetRule> getGiveRules() {
        return new ArrayList<>(giveRules);
    }

    /**
     * Returns the starting location name.
     *
     * @return start location
     */
    public String getStartLocationName() {
        return startLocationName;
    }

    /**
     * Returns the names of objects that should begin in the player's inventory.
     *
     * @return list of item names
     */
    public List<String> getStartingInventory() {
        return new ArrayList<>(startingInventory);
    }

    /**
     * Returns the maximum number of turns allowed.
     *
     * @return turn limit, or null if none
     */
    public Integer getTurnLimit() {
        return turnLimit;
    }

    /**
     * Returns the message shown when the game starts.
     *
     * @return start message
     */
    public String getStartMessage() {
        return startMessage;
    }
}
