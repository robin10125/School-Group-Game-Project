package application;

/**
 * File: CommandResult.java
 * Description: Represents the result of a command execution, containing status flags, message output, and whether the GameState changed.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
 */

 /**
 * CommandResult represents the outcome of executing a player command. It takes in all information the UI needs to respond
  * to an action, including the success or the failure of it, a message to display, and whether the game state changed
  * and whether the game has been finished or won.
 */
public class CommandResult {

    private final boolean success;
    private final String message;
    private final boolean gameFinished;
    private final boolean stateChanged;
    private final boolean won;

    /**
     * Constructs a new CommandResult.
     *
     * @param success      true if the command succeeded
     * @param message      message to display to the player
     * @param gameFinished true if the game has ended
     * @param stateChanged true if the UI should refresh its state
     */
    public CommandResult(boolean success, String message,
                         boolean gameFinished, boolean stateChanged) {
        this(success, message, gameFinished, stateChanged, false);
    }

    /**
     * Constructs a new CommandResult with win status.
     *
     * @param success      true if the command succeeded
     * @param message      message to display to the player
     * @param gameFinished true if the game has ended
     * @param stateChanged true if the UI should refresh its state
     * @param won          true if the player won (only meaningful if gameFinished is true)
     */
    public CommandResult(boolean success, String message,
                         boolean gameFinished, boolean stateChanged, boolean won) {
        this.success = success;
        this.message = message;
        this.gameFinished = gameFinished;
        this.stateChanged = stateChanged;
        this.won = won;
    }

    /**
     * Returns whether the command succeeded.
     *
     * @return success flag
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the textual output of this command.
     *
     * @return command message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns whether the game has ended.
     *
     * @return true if finished, false otherwise
     */
    public boolean isGameFinished() {
        return gameFinished;
    }

    /**
     * Returns whether the GameState has changed and the UI should refresh.
     *
     * @return true if changed, false otherwise
     */
    public boolean hasStateChanged() {
        return stateChanged;
    }

    /**
     * Returns whether the player won the game.
     *
     * @return true if won, false otherwise
     */
    public boolean isWon() {
        return won;
    }
}
