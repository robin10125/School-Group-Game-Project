package adventure.ui;

import adventure.engine.GameEngine;
import adventure.engine.GameState;
import adventure.engine.CommandResult;
import adventure.model.Connection;
import adventure.model.GameObject;
import adventure.model.Character;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * File: GameController.java
 * Description:
 *     Mediates between the view layer and the application layer. Receives
 *     user input from the UI and invokes methods on the GameEngine, then
 *     refreshes the MainWindow with updated GameState and messages.
 * Authors: 
 * Robin Hylands 
 * 
 * 
 * The GameController wires up event listeners, interprets commands,
 * and coordinates updates between engine and views.
 */
public class GameController {

    private GameEngine engine;
    private MainWindow mainWindow;

    /**
     * Constructs a controller for the given engine and main window.
     *
     * @param engine     the game engine that processes commands
     * @param mainWindow the main UI window to update after commands
     */
    public GameController(GameEngine engine, MainWindow mainWindow) {
        this.engine = engine;
        this.mainWindow = mainWindow;
    }

    /**
     * Initializes the game by wiring listeners and performing the
     * first refresh of the UI.
     */
    public void initializeGame() {
        wireCommandListeners();
        GameState state = engine.getState();
        mainWindow.refresh(state);
        mainWindow.displayMessage(state.getLastOutput());
    }

    /**
     * Attaches listeners to the command panel and other interactive
     * controls in the window.
     */
    private void wireCommandListeners() {
        CommandPanel commandPanel = mainWindow.getCommandPanel();
        commandPanel.setCommandListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTextCommand(commandPanel.getCommandText());
                commandPanel.clearCommandText();
            }
        });
    }

    /**
     * Handles a raw text command entered by the player.
     * This method should parse the text and dispatch to the appropriate
     * engine method (go, take, drop, use, etc.).
     *
     * @param commandText the text entered by the player
     */
    private void handleTextCommand(String commandText) {
        if (commandText == null || commandText.isBlank()) {
            return;
        }

        // Placeholder behavior: simply echo the command.
        CommandResult result = new CommandResult(true,
                "You entered: " + commandText, false, false);
        processResult(result);
    }

    /**
     * Executes a "go" command using the given connection.
     *
     * @param connection the connection to follow
     */
    public void executeGo(Connection connection) {
        CommandResult result = engine.go(connection);
        processResult(result);
    }

    /**
     * Executes a "drop" command for the given object.
     *
     * @param obj the object to drop
     */
    public void executeDrop(GameObject obj) {
        CommandResult result = engine.drop(obj);
        processResult(result);
    }

    /**
     * Executes a "use" command on two objects.
     *
     * @param subject object being used
     * @param target  object being targeted
     */
    public void executeUse(GameObject subject, GameObject target) {
        CommandResult result = engine.use(subject, target);
        processResult(result);
    }

    /**
     * Executes a "give" command, offering an item to a character.
     *
     * @param item   item being offered
     * @param target character receiving the item
     */
    public void executeGive(GameObject item, Character target) {
        CommandResult result = engine.give(item, target);
        processResult(result);
    }

    /**
     * Processes the result of a command by updating the UI and
     * handling finish conditions.
     *
     * @param result the CommandResult produced by the engine
     */
    private void processResult(CommandResult result) {
        mainWindow.displayMessage(result.getMessage());

        if (result.hasStateChanged()) {
            mainWindow.refresh(engine.getState());
        }

        if (result.isGameFinished()) {
            mainWindow.disableInput();
        }
    }
}
