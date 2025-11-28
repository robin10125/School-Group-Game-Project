package application;

import domain.*;

import java.io.IOException;
import java.util.*;
import java.io.Reader;
import java.io.FileReader;
import com.google.gson.Gson;


/**
 * File: WorldFactory.java
 * Description: Responsible for loading world data, constructing all domain-layer objects, and returning a fully initialized World instance.
 * Authors: 
 * Robin Hylands 
 * 
 */
/** 
 * 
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
        
        //create gson instance
        Gson gson = new Gson();
        try (Reader reader = new FileReader(filePath)) {
            
        	GameData data = gson.fromJson(reader, GameData.class);
        	if (data.locations != null) {
        		for (Location loc : data.locations) {
        		world.addLocation(loc);
        		}
        	}
        	
        	this.startLocationName = data.startLocation.getName();
        	this.startMessage = data.startMessage;
        	this.turnLimit = data.turnLimit;
        	if (data.startingInventory != null) {
        		this.startingInventory.addAll(data.startingInventory);
        	}
        	
        	for (Location loc: world.getLocations()) {
        		
        	}
      
        } catch (IOException e) {
            e.printStackTrace();
            // Handle the error appropriately (e.g., show a dialog to the user)
        }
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
    
    private static class GameData {
        
    	// These variable names MUST match the keys in your JSON file exactly
        List<Location> locations;
        Location startLocation; 
        // If your JSON has "startingInventory": ["key", "map"]
        List<String> startingInventory; 
        
        int turnLimit;
        String startMessage;
        List<GameObject> items;
        
        List<UseRule> useRules;
        List<GetRule> giveRules;
        
    }

}


