package adventure.engine;

import adventure.model.*;

/**
 * File: GameState.java
 * Description:
 *     Holds all mutable state of the running game, including current location,
 *     inventory, turns taken, and finished status.
 * Authors: 
 * Robin Hylands 
 * 
 * 
 * Responsibilities:
 *     - Track and mutate current location
 *     - Manage player inventory
 *     - Track turn count / limits
 *     - Store last output and finish message
 */
public class GameState {

    private Location currentLocation;
    private String currentLocationName;
    private Inventory inventory;
    private int turnsTaken = 0;
    private int turnLimit;
    private boolean finished = false;
    private String lastOutput;
    private String finishedMessage;

    /**
     * Constructs a new GameState.
     *
     * @param startLocation the initial player location
     * @param startingItems names of items that should start in inventory
     * @param turnLimit maximum number of allowed turns
     * @param startMessage opening game text
     */
    public GameState(Location startLocation, 
                     java.util.List<String> startingItems,
                     int turnLimit,
                     String startMessage) {

        this.currentLocation = startLocation;
        this.currentLocationName = startLocation.getName();
        this.turnLimit = turnLimit;
        this.lastOutput = startMessage;
        this.inventory = new Inventory();
    }

    /**
     * Returns the player’s current location.
     *
     * @return current location object
     */
    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * Returns the name of the current location.
     *
     * @return location name
     */
    public String getCurrentLocationName() {
        return currentLocationName;
    }

    /**
     * Sets the player’s current location.
     *
     * @param location the new location
     */
    public void setCurrentLocation(Location location) {
        this.currentLocation = location;
        this.currentLocationName = location.getName();
    }

    /**
     * Returns the player's inventory.
     *
     * @return inventory
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Returns number of turns used so far.
     *
     * @return turns taken
     */
    public int getTurnsTaken() {
        return turnsTaken;
    }

    /**
     * Returns the maximum allowed turns.
     *
     * @return turn limit
     */
    public int getTurnLimit() {
        return turnLimit;
    }

    /**
     * Increments the turn count by one.
     */
    public void incrementTurns() {
        turnsTaken++;
    }

    /**
     * Checks if the turn limit has been reached.
     *
     * @return true if reached, false otherwise
     */
    public boolean hasTurnLimitReached() {
        return turnsTaken >= turnLimit;
    }

    /**
     * Marks the game as finished and stores the finish message.
     *
     * @param message message displayed to the player
     */
    public void finish(String message) {
        this.finished = true;
        this.finishedMessage = message;
    }

    /**
     * Returns true if the game is finished.
     *
     * @return finished status
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Returns the final game message.
     *
     * @return finish message
     */
    public String getFinishMessage() {
        return finishedMessage;
    }

    /**
     * Returns the last output message displayed to the player.
     *
     * @return last output
     */
    public String getLastOutput() {
        return lastOutput;
    }

    /**
     * Updates the last output message.
     *
     * @param message text to display
     */
    public void setLastOutput(String message) {
        this.lastOutput = message;
    }
}
