package application;

import domain.*;
import domain.Character;

import java.util.List;

/**
 * File: GameEngine.java
 * Description: Coordinates gameplay by applying commands to the game world and updating the GameState. Acts as the central application-layer controller.
 * Authors: 
 * Robin Hylands
 *  
 */
/**
 * [class description]
 */
public class GameEngine {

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
        this.world = world;
        this.useRules = useRules;
        this.giveRules = giveRules;
        this.state = state;
    }
    
    private CommandResult checkEnd(CommandResult result) {
    	
    	if (state.hasTurnLimitReached() && !result.isGameFinished()) {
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
        
        Location newLocation = connection.getDestination();
        state.setCurrentLocation(newLocation);
        if (newLocation.isEnding()) {
        	String endMessage = newLocation.getDescription();
        	state.finish(true, endMessage);
        	return new CommandResult(true, endMessage, true, true, true);
        }
        
        CommandResult success = new CommandResult(
        		true,
                "You move to " + connection.getDestination().getName(),
                false, 
                true
                );
        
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

        if (!state.getInventory().getItems().contains(obj)) {
            return checkEnd(new CommandResult(false, "You don't have that item.", false, false));
        }

        state.getInventory().remove(obj);
        state.getCurrentLocation().addObject(obj);
        return checkEnd(new CommandResult(true, "You dropped " + obj.getName(), false, true));
    }

    /**
     * Returns a summary of the inventory contents.
     *
     * @return CommandResult showing inventory items
     */
    public CommandResult inventory() {
        List<GameObject> items = state.getInventory().getItems();
        StringBuilder msg = new StringBuilder("You are carrying:\n");

        if (items.isEmpty()) {
            msg.append("Nothing.");
        } else {
            for (GameObject o : items) {
                msg.append("- ").append(o.getName()).append("\n");
            }
        }

        return new CommandResult(true, msg.toString(), false, false);
    }

    /**
     * Examines an object and returns its description.
     *
     * @param obj the object to examine
     * @return description of the object
     */
    public CommandResult examine(GameObject obj) {
    	
    	String examine_text = obj.getDescription();
    	List<GameObject> contents = obj.getContained();
    	if (!contents.isEmpty()) {
    		examine_text += "\nContains: ";
    		for (GameObject inner : contents){
    			examine_text += "\n" + inner.getName();
    		}
    		
    	}
        return new CommandResult(true, examine_text, false, false);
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
            	boolean subjectInInv = state.getInventory().getItems().contains(subject);
                boolean targetInInv = state.getInventory().getItems().contains(target);
                
            	List<GameObject> produced = rule.getProducts();
                for (GameObject obj : produced) {
                	state.getCurrentLocation().addObject(obj); 
                }
                
                List<Character> characters = rule.getCharacters();
                for (Character character : characters) {
                	state.getCurrentLocation().addCharacter(character);
                }
                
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

                if (targetInInv) {
                    state.getInventory().remove(target);
                } else {
                    state.getCurrentLocation().removeObject(target);
                }
                
            	return checkEnd(new CommandResult(true, rule.getNarration(), false, true));
            }
        }
        return checkEnd(new CommandResult(false, "Nothing happens.", false, false));
    }

    /**
     * Talks to a character.
     *
     * @param npc the NPC to talk to
     * @return phrase or default message
     */
    public CommandResult talk(Character npc) {
        state.incrementTurns();
        return checkEnd(new CommandResult(true, npc.getPhrase(), false, false));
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
            if (rule.appliesTo(target) && rule.matches(item)) {
            	state.getInventory().remove(item);
            	for (GameObject obj : rule.getRewards()) {
            		state.getInventory().add(obj);
            	}
            	boolean endGame = rule.endsGame();
            	if (endGame) state.finish(true, "Congratulations, you have won!"); //TODO: custom rule specific message
                return checkEnd(new CommandResult(true, rule.getNarration(), endGame, true, endGame));
            }
        }
        return checkEnd(new CommandResult(false, "They don't want that.", false, false));
    }
    
    public CommandResult pickUp(GameObject obj) {
    	state.incrementTurns();
    	
    	//check if object exists in this location
    	if(!state.getCurrentLocation().getObjects().contains(obj)) return checkEnd(new CommandResult(false, "That object isn't here.", false, false));
    	
    	//check if object is fixed
    	if (obj.isFixed()) return checkEnd(new CommandResult(false, "You can't pick that up", false, false));
    	
    	//move object to inventory
    	state.getCurrentLocation().removeObject(obj);
    	state.getInventory().add(obj);
    	
    	return checkEnd(new CommandResult(true, "You pick up " + obj.getName(), false, true));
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
