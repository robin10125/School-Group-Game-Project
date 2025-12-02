package application;

import domain.*;
import domain.Character;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * File: GameEngine.java
 * Description: Coordinates gameplay by applying commands to the game world and updating the GameState. Acts as the central application-layer controller.
 * Authors: 
 * Robin Hylands
 * Alex Nguyen
 * Hassan Dakhil
 */
/**
 * GameEngine serves as the core application-layer controller that drives all gameplay logic. It receives high-level
 * commands from the UI or parser, applies them to the underlying World model, and updates the GameState to reflect
 * the player's actions. The Engine is responsible for many actions such as managing movement between locations and
 * enforcing win/lose conditions,executing interactions such as using objects, examining items, talking to characters,
 * giving items, picking up objects, and purchasing shop goods. It also applies the UseRule and GiveRule logic as well
 * as tracks turn counts.
 */
public class GameEngine {
    private static GameEngine instance = null;

    private final World world;
    private final GameState state;
    private final List<UseRule> useRules;
    private final List<GiveRule> giveRules;

    /**
     * Constructs a GameEngine using data loaded from a file.
     *
     * @param dataPath path to the world data file
     */
    public GameEngine(String dataPath) {
        instance = this;

        WorldFactory factory = new WorldFactory();
        this.world = factory.buildFromFile(dataPath);
        this.useRules = factory.getUseRules();
        this.giveRules = factory.getGiveRules();
        this.state = new GameState(
                world.getLocation(factory.getStartLocationName()),
                factory.getStartingInventory(),
                factory.getTurnLimit(),
                factory.getStartMessage(),
                world.getLocations()
        );
    }
    
    /**
     * Constructor for TESTING PURPOSES.
     * Allows injecting a specific world state directly without loading a file.
     * * @param world     The game world
     * @param useRules  The list of use rules
     * @param giveRules The list of give rules
     * @param state     The pre-configured game state
     */
    public GameEngine(World world, List<UseRule> useRules, List<GiveRule> giveRules, GameState state) {
        instance = this;

        this.world = world;
        this.useRules = useRules;
        this.giveRules = giveRules;
        this.state = state;
    }

    public static GameEngine getInstance() {
        return instance;
    }

    private CommandResult checkEnd(CommandResult result) {
    	
    	// Check if turn limit has been reached (after the turn was incremented)
    	if (state.getTurnsTaken() > state.getTurnLimit() && !result.isGameFinished()) {
            state.finish(false, "GAME OVER: You have run out of turns!");
            return new CommandResult(false, state.getFinishMessage(), true, true, false);
        }
    	
        return result;
    }

    /**
     * Executes a movement command to the given connection.
     *
     * @param connection the connection the player wants to follow
     * @return a CommandResult summarizing success, message, and state changes
     */
    public CommandResult go(Connection connection) {
        
    	state.incrementTurns();

        if (connection.getDestination() == null) {
            return checkEnd(new CommandResult(false, "You can't go that way.", false, true));
        }

        final Location currentLocation = state.getCurrentLocation();
        final Location newLocation = connection.getDestination();

        // Check if location requires an item in inventory and isn't unlocked.
        final String requiredItem = newLocation.getRequiresItem();
        boolean isUnlocked = state.isLocationUnlocked(newLocation.getName());
        
        // If location requires an item, check if player has it
        if (!isUnlocked && requiredItem != null && !requiredItem.isEmpty() && !newLocation.isRequiresItemToLeave()) {
            GameObject requiredObj = world.getObject(requiredItem);
            if (requiredObj != null && state.getInventory().getQuantity(requiredObj) <= 0) {
                return checkEnd(new CommandResult(false, "You need " + requiredItem + " to enter " + newLocation.getName() + ".", false, false));
            }
        }

        if (currentLocation.getRequiresItem() != null) {
            if (currentLocation.isRequiresItemToLeave() && !state.getInventory().contains(currentLocation.getRequiresItem())) {
                return checkEnd(new CommandResult(false, "You need a " + currentLocation.getRequiresItem() + " to leave! Go find it.", false, false));
            }
        }

        state.setCurrentLocation(newLocation);

        if (!isUnlocked) {
            state.unlockLocation(newLocation.getName());
        }

        // Check if entering this location should end the game
        boolean endGame = newLocation.isWinOnEnter();
        if (endGame) {
            state.finish(true, "Congratulations, you have won!");
        }

        CommandResult success = new CommandResult(true, "You move to " + connection.getDestination().getName(), endGame, true, endGame);
        
        return checkEnd(success);
    }

    /**
     * Executes a request to drop an object.
     *
     * @param obj the object to drop
     * @return result summary
     */
    public CommandResult drop(GameObject obj) {
        state.incrementTurns();

        if (!state.getInventory().contains(obj)) {
            return checkEnd(new CommandResult(false, "You don't have that item.", false, false));
        }

        state.getInventory().remove(obj);
        state.getCurrentLocation().addObject(obj, 1);
        return checkEnd(new CommandResult(true, "You dropped " + obj.getName(), false, true));
    }

    /**
     * Returns a summary of the inventory contents.
     *
     * @return CommandResult showing inventory items
     */
    public CommandResult inventory() {
        String msg = state.getInventory().listItemsForDisplay();
        return new CommandResult(true, "You are carrying:\n" + msg, false, false);
    }

    /**
     * Get the world object
     * @return world object
     */
    public World getWorld() {
        return this.world;
    }

    /**
     * Examines an object and returns its description.
     *
     * @param obj the object to examine
     * @return description of the object
     */
    public CommandResult examine(GameObject obj) {
    	
    	StringBuilder examine_text = new StringBuilder(obj.getDescription());
    	List<GameObject> contents = new ArrayList<>(obj.getContained());

    	if (!contents.isEmpty()) {
    		examine_text.append("\nContains: ");
    		// Count quantities of each object type
    		Map<GameObject, Integer> quantityMap = new HashMap<>();
    		for (GameObject inner : contents) {
    			quantityMap.put(inner, quantityMap.getOrDefault(inner, 0) + 1);
    		}
    		
    		for (Map.Entry<GameObject, Integer> entry : quantityMap.entrySet()) {
    			GameObject inner = entry.getKey();
    			int quantity = entry.getValue();
    			if (quantity > 1) {
    				examine_text.append("\n").append(inner.getName()).append(" (x").append(quantity).append(")");
    			} else {
    				examine_text.append("\n").append(inner.getName());
    			}

    			// If object is fixed, add contents to player inventory; otherwise add to location
    			if (obj.isFixed()) {
    				state.getInventory().add(inner, entry.getValue());
    			} else {
    				state.getCurrentLocation().addObject(inner, entry.getValue());
    			}
    		}
            obj.getContained().clear();
    		
    	}
        return new CommandResult(true, examine_text.toString(), false, false);
    }

    /**
     * Uses one object on another using the rule set.
     *
     * @param subject the object being used
     * @param target  the object being targeted
     * @return rule narration or failure message
     */
    public CommandResult use(GameObject subject, GameObject target) {
        state.incrementTurns();

        for (UseRule rule : useRules) {
            if (rule.matches(subject, target)) {

                //determine source of items
                boolean subjectInInv = state.getInventory().contains(subject);
                boolean targetInInv = (target != null) && state.getInventory().contains(target);

                // Determines where results will go
                boolean resultsToInventory = false;
                if (subjectInInv) {
                    if (target == null) {
                        resultsToInventory = true;
                    } else {
                        if (targetInInv) {
                            resultsToInventory = true;
                        }
                    }
                }

                // Produced Objects
                Map<GameObject, Integer> rewards = rule.getRewards();
                for (Map.Entry<GameObject, Integer> obj : rewards.entrySet()) {
                    if (resultsToInventory) {
                        state.getInventory().add(obj.getKey(), obj.getValue());
                    } else {
                        state.getCurrentLocation().addObject(obj.getKey(), obj.getValue());
                    }
                }

                // Spawn any characters
                List<Character> characters = rule.getCharacters();
                for (Character character : characters) {
                	state.getCurrentLocation().addCharacter(character);
                }

                // Add any new connections
                List<Connection> connections = rule.getConnections();
                for (Connection connection : connections) {
                	state.getCurrentLocation().addConnection(connection);
                }
                
                //Remove used objects from their source (location vs inventory)
                if (subjectInInv) {
                    state.getInventory().remove(subject);
                } else {
                    state.getCurrentLocation().removeObject(subject);
                }

                // Remove target if there is one
                if (target != null) {
                    if (targetInInv) {
                        state.getInventory().remove(target);
                    } else {
                        state.getCurrentLocation().removeObject(target);
                    }
                }
                
            	return checkEnd(new CommandResult(true, rule.getNarration(), false, true));
            }
        }
        return checkEnd(new CommandResult(false, "Nothing happens.", false, false));
    }

    /**
     * Talks to a character.
     * Also checks for giveRules with object: null that should fire on talk.
     *
     * @param npc the NPC to talk to
     * @return phrase or default message, or giveRule result if applicable
     */
    public CommandResult talk(Character npc) {
        state.incrementTurns();

        // Get the current phrase (this increments dialogueIndex)
        String phrase = npc.getPhrase();
        
        // Check if dialogue is now complete after getting this phrase
        boolean dialogueComplete = npc.isDialogueComplete();

        // Check if this character is pickable by checking if there is a game object with same name thats pickable.
        final GameObject gameObject = this.world.getObject(npc.getName() + "-Obj");
        boolean isPickableCharacter = gameObject != null && gameObject.isPickable();
//
        // Check for giveRules that match items in player's inventory when talking
        for (GiveRule rule : giveRules) {
            if (rule.appliesTo(npc) && !rule.isUsed()) {
                GameObject requiredItem = null;

                for (GameObject invItem : state.getInventory().getItems()) {
                    if (rule.matches(invItem)) {
                        requiredItem = invItem;
                        break;
                    }
                }

                // If player has the required item, execute the give rule
                if (requiredItem != null) {
                    rule.markAsUsed();

                    state.getInventory().remove(requiredItem);

                    for (Map.Entry<GameObject, Integer> entry : rule.getRewards().entrySet()) {
                        state.getInventory().add(entry.getKey(), entry.getValue());
                    }

                    boolean endGame = rule.endsGame();
                    if (endGame) {
                        state.finish(true, "Congratulations, you have won!");
                    }

                    return checkEnd(new CommandResult(true, phrase + "\n\n" + rule.getNarration(), endGame, true, endGame));
                }
            }
        }

        // Check for giveRules with object: null (interaction rules that fire on talk)
        for (GiveRule rule : giveRules) {
            if (rule.isTalkRule(npc) && dialogueComplete && !rule.isUsed()) {
                System.out.println("LETS GO");
                // Mark rule as used to prevent repeated rewards
                rule.markAsUsed();
                
                // Drop rewards on the ground (current location)
                for (Map.Entry<GameObject, Integer> entry : rule.getRewards().entrySet()) {
                    state.getCurrentLocation().addObject(entry.getKey(), entry.getValue());
                }

                boolean endGame = rule.endsGame();
                if (endGame) {
                    state.finish(true, "Congratulations, you have won!");
                }

                String combinedMessage = phrase + "\n\n" + rule.getNarration();
                
                // If character is pickable and dialogue is complete, add them to inventory and check if character is already in.
                if (isPickableCharacter && !state.getInventory().contains(npc)) {
                    state.getCurrentLocation().removeCharacter(npc);
                    state.getInventory().add(gameObject);
                    combinedMessage += "\n\n" + npc.getName() + " is now following you.";
                }
                
                return checkEnd(new CommandResult(true, combinedMessage, endGame, true, endGame));
            } else if (rule.appliesTo(npc) && !rule.isUsed()) {
                GameObject requiredItem = null;

                for (GameObject invItem : state.getInventory().getItems()) {
                    if (rule.matches(invItem)) {
                        requiredItem = invItem;
                        break;
                    }
                }

                // If player has the required item, execute the give rule
                if (requiredItem != null) {
                    rule.markAsUsed();

                    state.getInventory().remove(requiredItem);

                    for (Map.Entry<GameObject, Integer> entry : rule.getRewards().entrySet()) {
                        state.getCurrentLocation().addObject(entry.getKey(), entry.getValue());
                    }

                    boolean endGame = rule.endsGame();
                    if (endGame) {
                        state.finish(true, "Congratulations, you have won!");
                    }

                    return checkEnd(new CommandResult(true, phrase + "\n\n" + rule.getNarration(), endGame, true, endGame));
                }
            }
        }

        // If character is pickable and dialogue is complete, add them to inventory and check if character is already in.
        if (isPickableCharacter && dialogueComplete && !state.getInventory().contains(npc)) {
            state.getCurrentLocation().removeCharacter(npc);
            state.getInventory().add(gameObject);
            return checkEnd(new CommandResult(true, phrase + "\n\n" + npc.getName() + " is now following you.", false, true));
        }

        // Normal talk - return character's phrase
        return checkEnd(new CommandResult(true, phrase, false, false));
    }

    /**
     * Offers an object to a character and checks give rules.
     *
     * @param item   item being offered
     * @param target NPC receiving the item
     * @return rule narration or failure message
     */
    public CommandResult give(GameObject item, Character target) {
        state.incrementTurns();

        for (GiveRule rule : giveRules) {
            if (rule.matches(target, item)) {
                rule.markAsUsed();
                
            	state.getInventory().remove(item);
                for (Map.Entry<GameObject, Integer> entry : rule.getRewards().entrySet()) {
                    state.getInventory().add(entry.getKey(), entry.getValue());
                }
            	boolean endGame = rule.endsGame();
            	if (endGame) {
                    state.finish(true, "Congratulations, you have won!"); //TODO: custom rule specific message
                }
                return checkEnd(new CommandResult(true, rule.getNarration(), endGame, true, endGame));
            }
        }
        return checkEnd(new CommandResult(false, "They don't want that.", false, false));
    }
    
    public CommandResult pickUp(GameObject obj) {
    	state.incrementTurns();
    	
    	//check if object exists in this location
    	if(!state.getCurrentLocation().getObjects().contains(obj)) return checkEnd(new CommandResult(false, "That object isn't here.", false, false));
    	
    	// Prevent picking up Characters
    	if (obj instanceof Character) {
    	    return checkEnd(new CommandResult(false, "You can't pick up characters. Talk to them instead.", false, false));
    	}
    	
    	//check if object is fixed
    	if (!obj.isPickable()) {
            return checkEnd(new CommandResult(false, "You can't pick that up", false, false));
        }
    	
    	// Check if object has requirements
    	if (obj.hasRequirements()) {
    	    GameObject requiredObj = world.getObject(obj.getRequiresObjectName());

            if (requiredObj == null) {
    	        return checkEnd(new CommandResult(false, "Required object " + obj.getRequiresObjectName() + " not found in world.", false, false));
    	    }

    	    int playerQuantity = state.getInventory().getQuantity(requiredObj);

            if (playerQuantity < obj.getRequiresMinCount()) {
    	        return checkEnd(new CommandResult(false, "You need at least " + obj.getRequiresMinCount() + " " + obj.getRequiresObjectName() + " to pick up " + obj.getName() + ". You only have " + playerQuantity + ".", false, false));
    	    }
    	}
    	
    	// Get the quantity of the object at this location
    	int quantity = state.getCurrentLocation().getQuantity(obj);
    	if (quantity <= 0) {
    	    return checkEnd(new CommandResult(false, "That object isn't here.", false, false));
    	}
    	
    	// Remove the full quantity from location and add to inventory
    	state.getCurrentLocation().removeObject(obj, quantity);
    	state.getInventory().add(obj, quantity);
    	
    	// Check if picking up this object should end the game
    	boolean endGame = obj.isWinOnPickup();

    	if (endGame) {
    	    state.finish(true, "Congratulations, you have won!");
    	}
    	
    	String message;

        if (quantity > 1) {
            message = "You pick up " + obj.getName() + " (" + quantity + "x)";
        } else {
            message = "You pick up " + obj.getName();
        }

    	return checkEnd(new CommandResult(true, message, endGame, true, endGame));
    }

    /**
     * Returns the current GameState for UI refresh.
     *
     * @return the game state
     */
    public GameState getState() {
        return state;
    }
    
}
