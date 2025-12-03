package view;

import application.GameEngine;
import application.GameState;
import application.CommandResult;
import domain.Connection;
import domain.GameObject;
import domain.Character;
import domain.Location;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

/**
 * File: GameController.java
 * Description: 
 * Mediates between the view layer and the application layer. 
 * Receives user input from the UI and invokes methods on the GameEngine, then refreshes the MainWindow with updated GameState and messages.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
 * Eyad Nasser
 */
/**
 * This class mediates between the userInterface and the GameEngine. It handles
 * all UI input, executes the corresponding game commands, and updates the MainWindow
 * based on the current GameState.
 */
public class GameController {

    private GameEngine engine;
    private MainWindow mainWindow;
    private InventoryWindow inventoryWindow;
    
    //state management
    private String pendingVerb = null;      // e.g., "PICK UP", "DROP", "USE"
    private GameObject pendingSubject = null;

    /**
     * Constructs a controller for the given engine and main window.
     *
     * @param engine     the game engine that processes commands
     * @param mainWindow the main UI window to update after commands
     */
    public GameController(GameEngine engine, MainWindow mainWindow) {
        
    	System.err.println(">>> CONTROLLER CONSTRUCTED <<<");
        this.engine = engine;
        this.mainWindow = mainWindow;
        this.inventoryWindow = new InventoryWindow();
        
        // Set callback to unhighlight inventory button when window closes
        this.inventoryWindow.setOnCloseCallback(() -> {
            mainWindow.getCommandPanel().resetHighlights();
        });
        
        // Set callbacks for inventory window actions
        this.inventoryWindow.setDropCallback((GameObject item) -> {
            executeDrop(item);
            // Refresh inventory window after drop
            inventoryWindow.updateInventory(engine.getState().getInventory());
        });
        
        this.inventoryWindow.setExamineCallback((GameObject item) -> {
            executeExamine(item);
            // Refresh inventory window after examine (in case contents were revealed)
            inventoryWindow.updateInventory(engine.getState().getInventory());
        });
        
        this.inventoryWindow.setUseCallback((GameObject item) -> {
            // Start use sequence with this item as the subject
            startUseSequence(item);
        });

        this.inventoryWindow.setGiveCallback((GameObject item) -> { //NEW
            // Start give sequence with this item as the subject
            startGiveSequence(item);
        });
    }

    /**
     * Initializes the game by wiring listeners and performing the
     * first refresh of the UI.
     */
    public void initializeGame() {
    	
    	System.err.println("INITIALIZE GAME STARTED");
    
    	wireCommandListeners(); //Detect clicks on commands
    	wireSystemListeners(); //detect menu clicks
    	wireNavigationListeners(); //detect clicks on connections
        wireListListeners(); // Detects clicks on Inventory/Location items
        wireBackgroundListeners(); //detect clicks on empty space
        GameState state = engine.getState();
        mainWindow.refresh(state);
        mainWindow.displayMessage(state.getLastOutput());
        
        // Update inventory window if it exists
        if (inventoryWindow != null) {
            inventoryWindow.updateInventory(state.getInventory());
        }
        
        System.err.println(">>> INITIALIZE GAME FINISHED <<<");
    }
    
    /**
     * This sets the state to wait for a target.
     */
    private void wireCommandListeners() {
        
    	System.err.println("   -> Wiring Command Buttons...");
    	
    	if (mainWindow.getCommandPanel() == null) {
            System.err.println("   !!! ERROR: CommandPanel is NULL !!!");
            return;
        }
    	
    	ActionListener listener = e -> {
        	
        	String action = e.getActionCommand(); // "PICKUP", "DROP", "USE", etc
        	System.out.println("DEBUG: Clicked " + action);
        	pendingVerb = action;
            pendingSubject = null; // Reset any previous partial commands
            
            mainWindow.getCommandPanel().highlightButton(action); //highlight button
            
            // Give feedback to user
            switch (action) {
                case "PICKUP": mainWindow.displayMessage("Select an item to pick up."); break;
                case "DROP": mainWindow.displayMessage("Select an item to drop."); break;
                case "TALK": mainWindow.displayMessage("Select a character to talk to."); break;
                case "EXAMINE": mainWindow.displayMessage("Select a fixed object to examine."); break;
                case "USE": mainWindow.displayMessage("Select an object to use."); break; //NEW
                case "GIVE": // NEW
                    mainWindow.displayMessage("Open the inventory and click Give on an item."); 
                    // Optionally auto-open inventory:
                    inventoryWindow.updateInventory(engine.getState().getInventory());
                    inventoryWindow.setVisible(true);
                    inventoryWindow.toFront();
                    break;


                case "INVENTORY": 
                    // Open inventory window
                    inventoryWindow.updateInventory(engine.getState().getInventory());
                    inventoryWindow.setVisible(true);
                    inventoryWindow.toFront();
                    return; // Don't set pending verb for inventory
            }
        };
     // Safety check
        if (mainWindow.getCommandPanel() != null) {
            mainWindow.getCommandPanel().setCommandListener(listener);
        } else {
            System.err.println("CRITICAL ERROR: CommandPanel is null!");
        }
    }

    private void wireNavigationListeners() {
    	
    	System.err.println("   -> Wiring nav Lists...");
    	ActionListener navigationListener = e -> {
            JButton button = (JButton) e.getSource();
            
            // Retrieve the hidden Connection object we stored in the View
            Connection connection = (Connection) button.getClientProperty("connection");
            
            // Execute the command
            if (connection != null) {
                executeGo(connection);
            }
        };
        mainWindow.getLocationView().setNavigationListener(navigationListener);
    }
    
    /**
     * Sets up menu actions
     */
    private void wireSystemListeners() {
        // Access the view via getter
        MenuView menu = mainWindow.getMenuView();

        // Remove old listeners before new game inorder to prevent any duplicates
        JMenuItem newGameItem = menu.getNewGameItem();
        for (ActionListener existingListener : newGameItem.getActionListeners()) {
            newGameItem.removeActionListener(existingListener);
        }
        newGameItem.addActionListener(e -> {
            // Logic to restart game
            engine = new GameEngine("data/game.json");
            initializeGame(); // Re-initialize the game with new engine
        });

        JMenuItem quitItem = menu.getQuitItem();
        for (ActionListener existingListener : quitItem.getActionListeners()) {
            quitItem.removeActionListener(existingListener);
        }
        quitItem.addActionListener(e -> {
            System.exit(0);
        });
    }
    
    /**
     * User clicks a Target in a List.
     * Capture the click and pass the object to the processing logic.
     */
    private void wireListListeners() {
    	System.err.println("   -> Wiring list Lists...");
        
        // Items panel (right side) - now shows location objects, not inventory
        JList<String> inventoryList = mainWindow.getInventoryView().getItemList();
        for (MouseListener existingListener : inventoryList.getMouseListeners()) {
            inventoryList.removeMouseListener(existingListener);
        }
        inventoryList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleListClick((JList<String>)e.getSource(), e, false); // false = location items, not inventory
            }
        });

        // Location objects list (below image) - alternative way to select objects
        JList<String> roomObjectsList = mainWindow.getLocationView().getRoomObjectsList();
        for (MouseListener existingListener : roomObjectsList.getMouseListeners()) {
            roomObjectsList.removeMouseListener(existingListener);
        }
        roomObjectsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleListClick((JList<String>)e.getSource(), e, false); // false = location items
            }
        });
    }
    
    /**
     * handles click of list item
     * @param list			list of clickables
     * @param e				click event
     * @param isInventory	whether inventory is clicked
     */ 
    private void handleListClick(JList<String> list, MouseEvent e, boolean isInventory) {
        int index = list.locationToIndex(e.getPoint());
        // Check if click is actually on an item item
        if (index >= 0 && list.getCellBounds(index, index).contains(e.getPoint())) {
            list.setSelectedIndex(index); // Set selection first
            
            // Get the actual object name (handles display names with quantities and NPC prefix)
            String name = mainWindow.getInventoryView().getSelectedItemName();
            
            System.err.println("LIST CLICKED: " + name + " (isInventory: " + isInventory + ")"); // Debug print
            
            if (name != null) {
                if (isInventory) {
                    // Clicked on inventory item
                    GameObject obj = findObjectInInventory(name);
                    if (obj != null) {
                        processTargetSelection(obj);
                    }
                } else {
                    // Clicked on location item - could be object or NPC
                    Location currentLocation = engine.getState().getCurrentLocation();
                    if (currentLocation != null) {
                        // Check if this is a character/NPC based on stored flag
                        JList<String> sourceList = (JList<String>) e.getSource();
                        boolean[] isCharacter = (boolean[]) sourceList.getClientProperty("isCharacter");
                        int clickedIndex = sourceList.getSelectedIndex();
                        
                        if (isCharacter != null && clickedIndex >= 0 && clickedIndex < isCharacter.length && isCharacter[clickedIndex]) {
                            // This is an NPC/Character - look it up as character first
                            Character character = currentLocation.getCharacter(name);
                            if (character != null) {
                                processTargetSelection(character);
                            } else {
                                System.err.println("Character not found: " + name);
                            }
                        } else {
                            // This is a regular object - try object first
                            GameObject obj = currentLocation.getObject(name);
                            if (obj != null) {
                                processTargetSelection(obj);
                            } else {
                                // Fallback: try as character if object not found
                                Character character = currentLocation.getCharacter(name);
                                if (character != null) {
                                    processTargetSelection(character);
                                } else {
                                    System.err.println("Object/Character not found: " + name);
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Reset if clicking whitespace
            resetState();
        }
        list.clearSelection();
   }
    
    /**
     * Sets listener for empty space that resets when clicked
     */
    private void wireBackgroundListeners() {
        MouseAdapter resetListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // User clicked the background panel, implying they want to cancel
                if (pendingVerb != null) {
                    mainWindow.displayMessage("Action cancelled.");
                    resetState();
                }
            }
        };

        // Attach to the main panels where a user might click "empty space"
        // Remove old listeners first to prevent duplicates
        for (MouseListener existingListener : mainWindow.getLocationView().getMouseListeners()) {
            mainWindow.getLocationView().removeMouseListener(existingListener);
        }
        mainWindow.getLocationView().addMouseListener(resetListener);
        
        for (MouseListener existingListener : mainWindow.getInventoryView().getMouseListeners()) {
            mainWindow.getInventoryView().removeMouseListener(existingListener);
        }
        mainWindow.getInventoryView().addMouseListener(resetListener);
        // Note: You might need to click specifically on the gray area around the lists
    }
    
    
    /**
     * Execute Logic based on pending Verb + selected Target.
     */
    private void processTargetSelection(GameObject target) {
        if (pendingVerb == null) {
            // No command button was pressed first
            mainWindow.displayMessage("Click a command button (Pick up, Use, etc.) first.");
            return;
        }
        
        System.err.println("EXECUTING: " + pendingVerb + " on " + target.getName());

        switch (pendingVerb) {
            case "PICKUP":
                executePickUp(target);
                resetState();
                break;

            case "DROP":
                executeDrop(target);
                resetState();
                break;

            case "EXAMINE":
                // Only allow examining fixed objects from main menu
                if (target.isFixed()) {
                    CommandResult examineResult = engine.examine(target);
                    mainWindow.displayMessage(examineResult.getMessage());
                    mainWindow.refresh(engine.getState());
                    if (inventoryWindow != null && inventoryWindow.isVisible()) {
                        inventoryWindow.updateInventory(engine.getState().getInventory());
                    }
                } else {
                    mainWindow.displayMessage("You can only examine fixed objects. Use the inventory window to examine items you're carrying.");
                }
                resetState();
                break;

            case "TALK":
                if (target instanceof Character) {
                    CommandResult res = engine.talk((Character) target);
                    mainWindow.displayMessage(res.getMessage());
                    mainWindow.refresh(engine.getState());
                    if (inventoryWindow != null && inventoryWindow.isVisible()) {
                        inventoryWindow.updateInventory(engine.getState().getInventory());
                    }
                } else {
                    mainWindow.displayMessage("You can't talk to that.");
                }
                resetState();
                break;

            case "USE":
                handleUseSequence(target);
                break;
                
            case "GIVE":
                handleGiveSequence(target);
                break;
        }
    }
    
    /**
     * Handles two-step GIVE logic.
     */
    private void handleGiveSequence(GameObject selection) { //MODIFIED
        if (pendingSubject == null) {
            // If they clicked a character before choosing an item, correct them
             if (selection instanceof Character) {
                mainWindow.displayMessage("First choose an item from your inventory to give.");
                return;
             }
            // Step 1: User selected the item
            pendingSubject = selection;
            mainWindow.displayMessage("Give " + selection.getName() + " to whom?");
        } else {
            // Step 2: User selected the character
            if (selection instanceof Character) {
                executeGive(pendingSubject, (Character) selection);
            } else {
                mainWindow.displayMessage("You can only give items to characters.");
            }
            resetState();
        }
    }
    
    /**
     * Handles the specific two-step logic for "USE [Subject] -> [Target]".
     */
    private void handleUseSequence(GameObject selection) {
        if (pendingSubject == null) {
            // This is the first click (The item being used)
            pendingSubject = selection;
            mainWindow.displayMessage("Use " + selection.getName() + " with what?");
        } else {
            // This is the second click (The target)
            executeUse(pendingSubject, selection);
            resetState();
        }
    }
    
    /**
     * Resets the controller to the "Idle" state.
     */
    private void resetState() {
        pendingVerb = null;
        pendingSubject = null;
        mainWindow.getCommandPanel().resetHighlights();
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
     * Executes a "pickUp" command, putting an object into the inventory
     *
     * @param item the object picked up
     */
    public void executePickUp(GameObject item) {
        CommandResult result = engine.pickUp(item);
        processResult(result);
    }
    
    /**
     * Executes an "examine" command on an object.
     *
     * @param item the object to examine
     */
    public void executeExamine(GameObject item) {
        CommandResult result = engine.examine(item);
        processResult(result);
    }
    
    /**
     * Starts a use sequence with the given item as the subject.
     * The user will then need to select a target object.
     *
     * @param subject the object to use
     */
    public void startUseSequence(GameObject subject) {
        pendingVerb = "USE";
        pendingSubject = subject;
        mainWindow.displayMessage("Using " + subject.getName() + ". Select a target object or location.");
    }

    /**
     * Starts a give sequence with the given item as the subject.
     * The user will then need to select a character in the location.
     *
     * @param item the object to give
     */
     public void startGiveSequence(GameObject item) {
        pendingVerb = "GIVE"; 
        pendingSubject = item;
        mainWindow.displayMessage("Give " + item.getName() + " to whom? Select a character in the room.");
     }



    /**
     * Processes the result of a command by updating the UI and
     * handling finish conditions.
     *
     * @param result the CommandResult produced by the engine
     */
    private void processResult(CommandResult result) {
        mainWindow.displayMessage(result.getMessage());
        
        mainWindow.refresh(engine.getState());
        
        // Update inventory window if visible
        if (inventoryWindow != null && inventoryWindow.isVisible()) {
            inventoryWindow.updateInventory(engine.getState().getInventory());
        }

        if (result.hasStateChanged()) {
            mainWindow.refresh(engine.getState());
            if (inventoryWindow != null && inventoryWindow.isVisible()) {
                inventoryWindow.updateInventory(engine.getState().getInventory());
            }
        }

        if (result.isGameFinished()) {
            mainWindow.disableInput();

            if (result.isWon()) {
                // Show custom win dialog
                WinDialog winDialog = new WinDialog(mainWindow);
                int choice = winDialog.showDialog();
                
                if (choice == JOptionPane.YES_OPTION) {
                    // Restart the game: create a fresh engine & refresh UI
                    engine = new GameEngine("data/game.json");
                    mainWindow.reset();
                    mainWindow.refresh(engine.getState());
                    mainWindow.enableInput();
                } else if (choice == JOptionPane.NO_OPTION) {
                    // Exit the app
                    System.exit(0);
                }
            } else {
                // Game Over - use standard dialog for now
                String body = result.getMessage();
                if (body == null || body.isEmpty()) {
                    body = "GAME OVER! You have ran out of turns! Try again?";
                }
                
                Object[] options = {"Restart", "Exit"};
                int choice = JOptionPane.showOptionDialog(mainWindow, body, "Game Over", JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
                
                if (choice == JOptionPane.YES_OPTION) {
                    // Restart the game: create a fresh engine & refresh UI
                    engine = new GameEngine("data/game.json");
                    mainWindow.reset();
                    mainWindow.refresh(engine.getState());
                    mainWindow.enableInput();
                } else if (choice == JOptionPane.NO_OPTION) {
                    // Exit the app
                    System.exit(0);
                }
            }
        }
    }

    /**
     * Helper method to find an object in the player's inventory by name.
     * @param name the name of the object to find
     * @return the GameObject if found, or null
     */
    private GameObject findObjectInInventory(String name) {
        if (name == null) return null;

        //Get list of objects from the engine
        for (GameObject obj : engine.getState().getInventory().getItems()) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        return null;
    }
    
    
    /**
     * Helper method to find an object in the current location by name
     * @param name the name of object
     */
    private GameObject findObjectInLocation(String name) {
        if (name == null) return null;

        //check generic objects
        for (GameObject obj : engine.getState().getCurrentLocation().getObjects()) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        //check characters
        for (Character c : engine.getState().getCurrentLocation().getCharacters()) {
            if (c.getName().equalsIgnoreCase(name) || ("[NPC] " + c.getName()).equals(name)) {
                return c;
            }
        }
        return null;
    }

}
