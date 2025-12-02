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
 * WorldFactory parses a JSON game data file and builds the in-memory World model, including the locations, objects
 * characters, and interaction rules. It also exposes metadata such as the starting location, turn limit, starting
 * inventory, and opening message for use by the GameEngine.
 */
public class WorldFactory {

    private final List<UseRule> useRules = new ArrayList<>();
    private final List<GiveRule> giveRules = new ArrayList<>();
    private String startLocationName;
    private final List<String> startingInventory = new ArrayList<>();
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
        	JsonGameData data = gson.fromJson(reader, JsonGameData.class);
        	
        	// Validate mandatory fields
        	if (data == null) {
        		throw new IllegalStateException("Failed to parse JSON: result is null");
        	}
        	
        	// Create maps for lookups
        	Map<String, GameObject> objectMap = new HashMap<>();
        	Map<String, Character> characterMap = new HashMap<>();
        	Map<String, Location> locationMap = new HashMap<>();
        	
        	// Convert objects from JSON to domain objects
        	for (JsonGameObject jsonGameObject : data.objects) {
        		final GameObject gameObject = new GameObject(
        			jsonGameObject.name,
        			jsonGameObject.description,
        			!jsonGameObject.canPickUp // fixed = !canPickUp
        		);

        		// Add attributes
        		if (jsonGameObject.attributes != null) {
        			for (String attr : jsonGameObject.attributes) {
        				gameObject.addAttribute(attr);
        			}
        		}

        		// Set pickup win condition if configured
        		if (jsonGameObject.winOnPickup != null && jsonGameObject.winOnPickup) {
        		    gameObject.setWinOnPickup(true);
        		}

				// Set purchase win condition if configured
				if (jsonGameObject.winOnPurchase != null && jsonGameObject.winOnPurchase) {
					gameObject.setWinOnPurchase(true);
				}

				// Set requirements if configured
				if (jsonGameObject.requires != null) {
					if (jsonGameObject.requires.objectName != null && jsonGameObject.requires.minCount != null) {
						gameObject.setRequiresObjectName(jsonGameObject.requires.objectName);
						gameObject.setRequiresMinCount(jsonGameObject.requires.minCount);
					}
				}

        		objectMap.put(jsonGameObject.name, gameObject);
        		world.addObject(gameObject);
        	}
        	
        	// Handle contains object relationships
        	for (JsonGameObject jsonGameObject : data.objects) {
				if (jsonGameObject.contains == null || jsonGameObject.contains.isEmpty()) {
					continue;
				}

				final GameObject parent = objectMap.get(jsonGameObject.name);

				if (parent == null) {
					continue;
				}

				// Process contains map (object name key to quantity value)
				for (Map.Entry<String, Integer> entry : jsonGameObject.contains.entrySet()) {
					String containedName = entry.getKey();
					int quantity = entry.getValue() != null ? entry.getValue() : 1;
					final GameObject contained = objectMap.get(containedName);

					if (contained != null) {
						for (int i = 0; i < quantity; i++) {
							parent.addContained(contained);
						}
					}
				}
        	}
        	
        	// Convert characters from JSON to domain objects
        	for (JsonCharacter jsonChar : data.characters) {
        		// Build shop items map from shopItems field
        		final Map<String, Map.Entry<String, Integer>> shopItems = new HashMap<>();

        		if (jsonChar.shopItems != null && !jsonChar.shopItems.isEmpty()) {
        		    for (Map.Entry<String, JsonShopCost> entry : jsonChar.shopItems.entrySet()) {
        		        String itemName = entry.getKey();
        		        JsonShopCost cost = entry.getValue();
        		        if (cost != null && cost.item != null && cost.amount != null) {
        		            shopItems.put(itemName, Map.entry(cost.item, cost.amount));
        		        }
        		    }
        		}
        		
        		final Character character = new Character(
        			jsonChar.responses != null ? jsonChar.responses : new ArrayList<>(),
        			jsonChar.wants != null ? jsonChar.wants : new ArrayList<>(),
        			jsonChar.name,
        			jsonChar.description,
        			shopItems.isEmpty() ? null : shopItems
        		);

				// Validate shop items exist in the world
				for (Map.Entry<String, Map.Entry<String, Integer>> entry : new HashMap<>(shopItems).entrySet()) {
					final GameObject gameObject = world.getObject(entry.getKey());

					if (gameObject == null) {
						character.getShopItems().remove(entry.getKey());
						System.err.println("ERROR: Object '" + entry.getKey() + "' in shop for '" + character.getName() + "' doesn't exist in game objects! Removed from shop.");
						continue;
					}

					final Map.Entry<String, Integer> value = entry.getValue();
					final GameObject costObject = world.getObject(value.getKey());

					if (costObject == null) {
						character.getShopItems().remove(entry.getKey());
						System.err.println("ERROR: Cost Object '" + value.getKey() + "' in shop for '" + character.getName() + "'s " + entry.getKey() + " item' doesn't exist in game objects! Removed from shop.");
					}
				}
        		
        		characterMap.put(jsonChar.name, character);
        		world.addObject(character);
        	}
        	
        	// Convert locations from JSON to domain objects
        	for (JsonLocation jsonLoc : data.locations) {
        		final Location location = new Location(
        			jsonLoc.name,
        			jsonLoc.description,
        			jsonLoc.picture,
						false,
        			jsonLoc.isEnding
        		);
        		
        		// Set location-specific flags
        		if (jsonLoc.lockExits != null) {
        			location.setLockExits(jsonLoc.lockExits);
        		}
        		if (jsonLoc.requiresDoorFixed != null) {
        			location.setRequiresDoorFixed(jsonLoc.requiresDoorFixed);
        		}
        		if (jsonLoc.winOnEnter != null && jsonLoc.winOnEnter) {
        		    location.setWinOnEnter(true);
        		}
        		if (jsonLoc.requiresItem != null && !jsonLoc.requiresItem.isEmpty()) {
        		    location.setRequiresItem(jsonLoc.requiresItem);
        		}
        		
        		// Add objects to location
        		if (jsonLoc.objects != null) {
        			for (String objName : jsonLoc.objects) {
        				final GameObject obj = objectMap.get(objName);

        				if (obj != null) {
        					location.addObject(obj, 1);
        				}
        			}
        		}
        		
        		// Add characters to location
        		if (jsonLoc.characters != null) {
        			for (String charName : jsonLoc.characters) {
        				final Character character = characterMap.get(charName);

        				if (character != null) {
        					location.addCharacter(character);
        				}
        			}
        		}
        		
        		// Add connections to location
        		if (jsonLoc.connections != null) {
        			for (JsonConnection jsonConn : jsonLoc.connections) {
        				final Connection connection = new Connection(
        					jsonConn.label, // name
        					jsonConn.description != null ? jsonConn.description : "", // description from JSON
        					jsonConn.target, // destinationName
        					jsonConn.label // label
        				);
        				location.addConnection(connection);
        			}
        		}
        		
        		locationMap.put(jsonLoc.name, location);
        		world.addLocation(location);
        	}
        	
        	// Resolve connection destinations
        	for (Location loc : world.getLocations()) {
        		for (Connection conn : loc.getConnections()) {
        			String destination_name = conn.getDestinationName();
        			Location dest_loc = world.getLocation(destination_name);
        			if (dest_loc != null) {
        				conn.setDestination(dest_loc);
        			} else {
						System.err.println();
        				System.err.println("WARNING: Connection to unknown location: '" + destination_name + "'");
						System.err.println();
        			}
        		}
        	}
        	
        	// Store starting location, turn limit, start message, and starting inventory
        	this.startLocationName = data.startingLocation;
        	this.turnLimit = data.turnLimit;
        	this.startMessage = data.startMessage != null ? data.startMessage : "";
        	
        	// Load starting inventory
        	if (data.startingInventory != null) {
        		this.startingInventory.clear();
        		this.startingInventory.addAll(data.startingInventory);
        	}
        	
        	// Convert use rules
        	for (JsonUseRule jsonRule : data.useRules) {
        		// Determine if object is an attribute or name
        		Selector subjectSelector;
        		if (jsonRule.object != null) {
        			if (objectMap.containsKey(jsonRule.object)) {
        				subjectSelector = new NameSelector(jsonRule.object);
        			} else {
        				// Not an object name, treat as attribute
        				subjectSelector = new AttributeSelector(jsonRule.object);
        			}
        		} else {
					System.err.println();
					System.err.println("WARNING: UseRule is missing the 'object' field!");
					System.err.println();
        			throw new IllegalStateException("UseRule missing 'object' field");
        		}
        		
        		Selector targetSelector;
        		if (jsonRule.with != null) {
        			// Check if it's an object name first, then location, then attribute
        			if (objectMap.containsKey(jsonRule.with)) {
        				targetSelector = new NameSelector(jsonRule.with);
        			} else if (locationMap.containsKey(jsonRule.with)) {
        				// Location names are treated as object names for selectors
        				targetSelector = new NameSelector(jsonRule.with);
        			} else {
        				// Not an object or location name, treat as attribute
        				targetSelector = new AttributeSelector(jsonRule.with);
        			}
        		} else {
        			// Null target - create a selector that won't match
        			targetSelector = new NameSelector("");
        		}
        		
        		// Convert produces to objects
        		List<GameObject> products = new ArrayList<>();
        		if (jsonRule.produces != null) {
        			for (String objName : jsonRule.produces) {
        				GameObject obj = objectMap.get(objName);
        				if (obj != null) {
        					products.add(obj);
        				}
        			}
        		}
        		
        		UseRule rule = new UseRule(
        			subjectSelector,
        			targetSelector,
        			jsonRule.text,
        			products,
        			new ArrayList<>(), // characters
        			new ArrayList<>()  // connections
        		);
        		this.useRules.add(rule);
        	}
        	
        	// Convert give rules
        	for (JsonGiveRule jsonRule : data.giveRules) {
        		Selector offeredSelector;
        		if (jsonRule.object != null) {
        			// Check if it's an object name first
        			if (objectMap.containsKey(jsonRule.object)) {
        				offeredSelector = new NameSelector(jsonRule.object);
        			} else {
        				// Not an object name, treat as attribute
        				offeredSelector = new AttributeSelector(jsonRule.object);
        			}
        		} else {
        			// Null object - this means the character accepts any object
        			// Use a special attribute selector as placeholder
        			offeredSelector = new AttributeSelector("__ANY__");
        		}
        		
        		// Convert givesToPlayer to objects with quantities
        		final Map<GameObject, Integer> rewards = new HashMap<>();

        		if (jsonRule.givesToPlayer != null) {
					final Map<String, Integer> rewardsMap = jsonRule.givesToPlayer;

					for (Map.Entry<String, Integer> entry : rewardsMap.entrySet()) {
						final GameObject gameObject = objectMap.get(entry.getKey());

						if (gameObject == null) {
							System.err.println("ERROR: Game Object " + entry.getKey() + " was not found in givesToPlayer for " + jsonRule.character + ".");
							continue;
						}

                        rewards.put(gameObject, entry.getValue());
                    }
        		}
        		
        		final GiveRule rule = new GiveRule(
        			jsonRule.character,
        			offeredSelector,
        			jsonRule.text,
        			jsonRule.gameEnding,
        			rewards
        		);
        		this.giveRules.add(rule);
        	}
      
        } catch (IOException e) {
            e.printStackTrace();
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

    
    // Inner classes for JSON parsing - match JSON structure exactly
    private static class JsonGameData {
        String startingLocation;
        Integer turnLimit;
        String startMessage;  // optional start message
        List<String> startingInventory;  // optional starting inventory
        List<JsonLocation> locations;
        List<JsonGameObject> objects;
        List<JsonCharacter> characters;
        List<JsonUseRule> useRules;
        List<JsonGiveRule> giveRules;
    }
    
    private static class JsonLocation {
        String name;
        String description;
        String picture;
        List<String> objects;
        List<String> characters;
        List<JsonConnection> connections;
        boolean isEnding;
        Boolean lockExits;
        Boolean requiresDoorFixed;
        Boolean winOnEnter;
        String requiresItem;  // Name of item required in inventory to enter this location
    }
    
    private static class JsonGameObject {
        String name;
        String description;
        List<String> attributes;
        boolean canPickUp;
        Map<String, Integer> contains;
        Boolean winOnPickup;
        Boolean winOnPurchase;
        JsonRequires requires;
    }
    
    private static class JsonRequires {
        String objectName;
        Integer minCount;
    }
    
    private static class JsonCharacter {
        String name;
        String description;
        List<String> responses;
        List<String> wants;
        List<String> gives;
        String location;
        Map<String, JsonShopCost> shopItems;  // optional - if null or empty, no shop
    }
    
    private static class JsonShopCost {
        String item;
        Integer amount;
    }
    
    private static class JsonConnection {
        String label;
        String target;
        String description;  // optional description
    }
    
    private static class JsonUseRule {
        String object;
        String with;  // nullable
        String text;
        List<String> produces;
    }
    
    private static class JsonGiveRule {
        String character;
        String object;  // nullable
        String text;
        Map<String, Integer> givesToPlayer;
        boolean gameEnding;
    }
}


