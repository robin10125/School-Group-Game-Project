package application;

import domain.*;
import domain.Character;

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
 *TODO make description of class
 */
public class WorldFactory {

    private List<UseRule> useRules = new ArrayList<>();
    private List<GiveRule> giveRules = new ArrayList<>();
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
       
        World world = new World();
        
        //create gson instance
        Gson gson = new Gson();
        try (Reader reader = new FileReader(filePath)) {
            
        	GameData data = gson.fromJson(reader, GameData.class);
        	if (data.locations != null) {
        		for (Location loc : data.locations) {
        			world.addLocation(loc);
        			for (GameObject obj : loc.getObjects()) {
        		        world.addObject(obj);
        		        // If items contain other items (containers), you might need recursion here
        		        for (GameObject inner : obj.getContained()) {
        		            world.addObject(inner);
        		        }
        		    }
        			//add characters to global list
        			for (Character c : loc.getCharacters()) {
        	            world.addObject(c);
        	        }
        			
        		}
        	}
        	
        	this.startLocationName = data.startLocation.getName();
        	this.startMessage = data.startMessage;
        	this.turnLimit = data.turnLimit;
        	
        	if (data.startingInventory != null) {
        		this.startingInventory.addAll(data.startingInventory);
        	}
        	
        	for(useRuleData useRuleData: data.useRules) {
        		Selector subject;
        		if (useRuleData.subjectAttribute != null) {
        			subject = new AttributeSelector(useRuleData.subjectAttribute);
        		} else {
        			subject = new NameSelector(useRuleData.subjectName);
        		}
        		Selector target = new NameSelector(useRuleData.targetName);
        		
        		//objects
        		List<GameObject> products = new ArrayList<>();
        		if (useRuleData.products != null) {
        	        for (GameObject obj : useRuleData.products) {
        	            products.add(obj);
        	        }
        	    }
        		
        		//characters
        		List<Character> characters = new ArrayList<>();
        		if (useRuleData.characters != null) {
        	        for (Character character : useRuleData.characters) {
        	        	characters.add(character);
        	        }
        	    }
        		
        		//connections
        		List<Connection> connections = new ArrayList<>();
        		if (useRuleData.connections != null) {
        	        for (Connection connection : useRuleData.connections) {
        	        	connections.add(connection);
        	        }
        	    }
        		
        		UseRule rule = new UseRule(subject, target, useRuleData.narration, products, characters, connections);
        	    this.useRules.add(rule);
        	}
        	
        	for (giveRuleData giveRuleData: data.giveRules) {
        		
        		Selector offeredSelector;
        		if (giveRuleData.offeredAttribute != null) {
        			offeredSelector = new AttributeSelector(giveRuleData.offeredAttribute);
        		} else {
        			offeredSelector = new NameSelector(giveRuleData.offeredName);
        		}
        		
        		//reward objects
        		List<GameObject> rewards = new ArrayList<>();
        		if (giveRuleData.rewardNames != null) {
        			for (String name : giveRuleData.rewardNames) {
        				GameObject obj = world.getObject(name);
        				if (obj != null) {
        					rewards.add(obj);
        				}
        			}
        		}
        		
        		GiveRule rule = new GiveRule(
        				giveRuleData.characterName,
        				offeredSelector,
        				giveRuleData.narration,
        				giveRuleData.gameEnding,
        				rewards
        				
        				);
        		this.giveRules.add(rule);
        				
        		
        	}
        	//configure connections' destination
        	for (Location loc: world.getLocations()) {
        		for (Connection conn: loc.getConnections()) {
        			String destination_name = conn.getDestinationName();
        			Location dest_loc = world.getLocation(destination_name);
        			if (dest_loc != null) {
        				conn.setDestination(dest_loc);
        			} else {
        				System.err.println("Warning: Connection to unknown location '" + destination_name + "'");
        			}
        		}
        	}
        	
        	
      
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle the error appropriately (e.g., show a dialog to user)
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
    public List<GiveRule> getGiveRules() {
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
        
        List<useRuleData> useRules;
        List<giveRuleData> giveRules;
        
    }
    
    private static class useRuleData {
    	
    	// The inputs (Strings from JSON)
        String subjectName;       // e.g., "Brass Key"
        String subjectAttribute;  // e.g., "sharp" (optional, if using attributes)
        String targetName;        // e.g., "Locked Door"
        
        // The output (Narration)
        String narration;
        
        // The results (List of strings references)
        List<GameObject> products;
        List<Character> characters;
        List<Connection> connections;
    }
    
    private static class giveRuleData {
        
    	String characterName;      // The specific NPC name (e.g., "King")
        
        // The Condition (What you are giving them)
        String offeredName;        // e.g., "Golden Apple"
        String offeredAttribute;   // e.g., "edible"
        
        // The Result
        String narration;
        List<String> rewardNames;  // Names of objects given back
        boolean gameEnding;        // The missing flag from instructions
    }
    

}


