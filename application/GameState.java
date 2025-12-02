package application;

import domain.*;

import java.util.*;

/**
 * File: GameState.java
 * Description: Holds all mutable state of the running game, including current location, inventory, turns taken, and finished status.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
 */ 
 /** 
 * GameState stores all mutable, data for the running game. It tracks player's current location, inventory contents,
  * turn count, and whether the game has ended or been won. It acts as the central record of gameplay progress that the
  * engine and UI update.
 */
public class GameState {

    private Location currentLocation;
    private String currentLocationName;
    private final Inventory inventory;
    private final Map<String, Location> allLocations = new HashMap<>();
    private final List<String> locationsUnlocked = new ArrayList<>();
    private int turnsTaken = 0;
    private final int turnLimit;
    private boolean finished = false;
    private boolean won = false;
    private String lastOutput;
    private String finishedMessage;

    /**
     * Constructs a new GameState.
     *
     * @param startLocation the initial player location
     * @param startingItems names of items that should start in inventory
     * @param turnLimit maximum number of allowed turns
     * @param startMessage opening game text
     * @param allLocations collection of all locations in the game world
     */
    public GameState(Location startLocation, 
                     List<String> startingItems,
                     int turnLimit,
                     String startMessage,
                     Collection<Location> allLocations) {

        this.currentLocation = startLocation;
        this.currentLocationName = startLocation.getName();
        this.turnLimit = turnLimit;
        this.lastOutput = startMessage;
        this.inventory = new Inventory();

        if (allLocations == null || allLocations.isEmpty()) {
            return;
        }

        for (Location loc : allLocations) {
            this.allLocations.put(loc.getName(), loc);
        }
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
     * If the limit is reached, the game is automatically finished.
     */
    public void incrementTurns() {
        this.turnsTaken++;
        if (hasTurnLimitReached()) {
            finish(false, "GAME OVER: You have run out of turns!");
        }
    }

    /**
     * Checks if the turn limit has been reached.
     *
     * @return true if reached, false otherwise
     */
    public boolean hasTurnLimitReached() {
        return turnsTaken > turnLimit;
    }

    /**
     * Marks the game as finished and stores the finish message.
     *
     * @param won true if the player won, false otherwise
     * @param message message displayed to the player
     */
    public void finish(boolean won, String message) {
        this.finished = true;
        this.won = won;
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
     * Returns whether the player won the game.
     *
     * @return true if won, false otherwise
     */
    public boolean isWon() {
        return this.won;
    }

    /**
     * Returns a collection of all locations in the game world.
     *
     * @return collection of all locations
     */
    public List<Location> getAllLocations() {
        return new ArrayList<>(this.allLocations.values());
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
    
    /**
     * Unlocks a location, allowing the player to enter it.
     *
     * @param locationName the name of the location to unlock
     */
    public void unlockLocation(String locationName) {
        if (locationName != null && !locationsUnlocked.contains(locationName)) {
            locationsUnlocked.add(locationName);
        }
    }
    
    /**
     * Checks if a location is unlocked.
     *
     * @param locationName the name of the location to check
     * @return true if the location is unlocked, false otherwise
     */
    public boolean isLocationUnlocked(String locationName) {
        return locationName != null && locationsUnlocked.contains(locationName);
    }
    
    /**
     * Returns the list of unlocked locations.
     *
     * @return a list of unlocked location names
     */
    public List<String> getLocationsUnlocked() {
        return new ArrayList<>(locationsUnlocked);
    }
}
