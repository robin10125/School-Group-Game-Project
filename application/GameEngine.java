package application;

import domain.*;
import domain.Character;

import java.util.ArrayList;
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
    private static GameEngine instance = null;

    private final World world;
    private final GameState state;
    private final List<UseRule> useRules;
    private final List<GiveRule> giveRules;
    private final Integer ticketsRequiredToWin;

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
        this.ticketsRequiredToWin = factory.getTicketsRequiredToWin();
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
        this.ticketsRequiredToWin = 40;  // Example for test cases.
    }

    public static GameEngine getInstance() {
        return instance;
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

        final GameObject gameWinningObject = this.findGameWinningObject();
        final Location newLocation = connection.getDestination();
        state.setCurrentLocation(newLocation);
        
        // If entering end location, check ticket count and warn if insufficient
        if (gameWinningObject != null && newLocation.isEnding()) {
            int playerTickets = state.getTickets();
            int needed = ticketsRequiredToWin != null ? ticketsRequiredToWin : 0;

            String message;
            if (playerTickets < needed) {
                // Player doesn't have enough tickets - warn them but don't fail yet
                // They can still try to pick up the trophy, which will trigger the failure
                message = "You enter the " + newLocation.getName() + " with only " + playerTickets + " tickets. You need at least " + needed + " tickets to claim the " + gameWinningObject.getName() + ".";
            } else {
                // Player has enough tickets - they can claim the trophy
                message = "You enter the " + newLocation.getName() + " with " + playerTickets + " tickets. You have enough to claim the " + gameWinningObject.getName() + "!";
            }
            return checkEnd(new CommandResult(true, message, false, true));
        }

        if (gameWinningObject == null && newLocation.isEnding()) {
            state.finish(true, "ERROR: There is no game winning object!");
            return new CommandResult(true, "ERROR: There is no game winning object!", true, true, true);
        }

        CommandResult success = new CommandResult(
        		true,
                "You move to " + connection.getDestination().getName(),
                false, 
                true
                );
        
        return checkEnd(success);
    }

    public GameObject findGameWinningObject() {
        for (Location location : this.world.getLocations()) {
            for (GameObject object : location.getObjects()) {
                if (object.isPickUpTicketWinCondition()) {
                    return object;
                }
            }
        }

        return null;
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
     * Also checks for giveRules with object: null that should fire on talk.
     *
     * @param npc the NPC to talk to
     * @return phrase or default message, or giveRule result if applicable
     */
    public CommandResult talk(Character npc) {
        state.incrementTurns();

        // Check for giveRules with object: null (interaction rules that fire on talk)
        for (GiveRule rule : giveRules) {
            if (rule.appliesTo(npc)) {
                for (GameObject obj : rule.getRewards()) {
                    state.getInventory().add(obj);
                }

                boolean endGame = rule.endsGame();
                if (endGame) {
                    state.finish(true, "Congratulations, you have won!");
                }
                return checkEnd(new CommandResult(true, rule.getNarration(), endGame, true, endGame));
            }
        }

        // Normal talk - return character's phrase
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
            if (rule.matches(target, item)) {
            	state.getInventory().remove(item);
                for (GameObject obj : rule.getRewards()) {
                    state.getInventory().add(obj);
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
    	
    	//check if object is fixed
    	if (obj.isFixed()) return checkEnd(new CommandResult(false, "You can't pick that up", false, false));

        // Special handling for Golden Apple Trophy - win condition
        if (obj.isPickUpTicketWinCondition()) {
            int playerTickets = state.getTickets();
            boolean won = ticketsRequiredToWin != null && playerTickets >= ticketsRequiredToWin;
            
            if (won) {
                // Player has enough tickets - allow pickup and win
                state.getCurrentLocation().removeObject(obj);
                state.getInventory().add(obj);
                String winMessage = "Congratulations! You have " + playerTickets + " tickets, which is enough to win! You pick up the " + obj.getName() + " and claim victory!";
                state.finish(true, winMessage);
                return checkEnd(new CommandResult(true, winMessage, true, true, true));
            } else {
                // Player doesn't have enough tickets - fail
                int needed = ticketsRequiredToWin != null ? ticketsRequiredToWin : 0;
                String failMessage = "GAME OVER: You have " + playerTickets + " tickets, but you needed at least " + needed + " to claim the " + obj.getName() + ". You have failed to win the contest.";
                state.finish(false, failMessage);
                return checkEnd(new CommandResult(false, failMessage, true, true, false));
            }
        }

        // Handle ticket objects - convert to ticket count
        if (obj.getName().contains(" Tickets")) {
            try {
                int amount = Integer.parseInt(obj.getName().replace(" Tickets", ""));
                state.getCurrentLocation().removeObject(obj);
                state.setTickets(state.getTickets() + amount);
                return checkEnd(new CommandResult(true, "You found tickets! (+" + amount + " tickets)", false, true));
            // Name didn't contain a number, so just add the object to player's inventory.
            } catch (NumberFormatException _) {}
        }
    	
    	//move object to inventory
    	state.getCurrentLocation().removeObject(obj);
    	state.getInventory().add(obj);
    	
    	return checkEnd(new CommandResult(true, "You pick up " + obj.getName(), false, true));
    }

    /**
     * Buys an item from a character's shop using tickets.
     *
     * @param itemName the name of the item to buy
     * @param seller   the character selling the item
     * @return result summary
     */
    public CommandResult buy(String itemName, Character seller) {
        state.incrementTurns();

        // Check if character is a shopkeeper
        if (!seller.isShopkeeper()) {
            return checkEnd(new CommandResult(false, seller.getName() + " doesn't sell anything.", false, false));
        }

        // Check if character is in current location
        if (!state.getCurrentLocation().getCharacters().contains(seller)) {
            return checkEnd(new CommandResult(false, seller.getName() + " is not here.", false, false));
        }

        // Get the cost from the shop
        Integer cost = seller.getItemCost(itemName);
        if (cost == null) {
            return checkEnd(new CommandResult(false, seller.getName() + " doesn't sell " + itemName + ".", false, false));
        }

        // Check if player has enough tickets
        int playerTickets = state.getTickets();

        if (playerTickets < cost) {
            return checkEnd(new CommandResult(false, "You don't have enough tickets. " + itemName + " costs " + cost + " tickets, but you only have " + playerTickets + ".", false, false));
        }

        // Find the item in the world
        final GameObject item = world.getObject(itemName);

        if (item == null) {
            return checkEnd(new CommandResult(false, "Item " + itemName + " not found in the world.", false, false));
        }

        // Remove tickets equal to the cost
        state.setTickets(state.getTickets() - cost);

        // Add item to inventory
        state.getInventory().add(item);

        return checkEnd(new CommandResult(true, "You bought " + itemName + " for " + cost + " tickets from " + seller.getName() + ".", false, true));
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
