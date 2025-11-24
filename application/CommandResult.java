package adventure.engine;

/**
 * File: CommandResult.java
 * Description:
 *     Represents the result of a command execution, containing status flags,
 *     message output, and whether the GameState changed.
 * Authors: 
 * Robin Hylands 
 *
 * Responsibilities:
 *     - Summarize whether an action succeeded
 *     - Store the output message
 *     - Indicate whether the game ended
 *     - Indicate whether the GameState should be refreshed
 */
public class CommandResult {

    private boolean success;
    private String message;
    private boolean gameFinished;
    private boolean stateChanged;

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
        this.success = success;
        this.message = message;
        this.gameFinished = gameFinished;
        this.stateChanged = stateChanged;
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
}
