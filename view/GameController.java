package view;

import application.GameEngine;
import application.GameState;
import application.CommandResult;
import domain.Connection;
import domain.GameObject;
import domain.Character;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

/**
 * File: GameController.java
 * Description: 
 * Mediates between the view layer and the application layer. 
 * Receives user input from the UI and invokes methods on the GameEngine, then refreshes the MainWindow with updated GameState and messages.
 * Authors: 
 * Robin Hylands 
 * 
 */
/**
 * 
 */
public class GameController {

    private GameEngine engine;
    private MainWindow mainWindow;
    private GameObject pendingSubject = null;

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
    	
    	wireSystemListeners();
    	wireNavigationListeners();
        wireObjectListeners();
        GameState state = engine.getState();
        mainWindow.refresh(state);
        mainWindow.displayMessage(state.getLastOutput());
    }
    
    /**
     * Helper method to find an object in the player's inventory by name.
     * * @param name the name of the object to find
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
     * Attaches listeners to the command panel and other interactive
     * controls in the window.
     */
    private void wireObjectListeners() {
    	
    	//Listener for Inventory Items (Source of Drop, Use, Examine)
        mainWindow.getInventoryView().getItemList().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    
                	//Select the item under the mouse
                    JList<String> list = (JList<String>) e.getSource();
                    int row = list.locationToIndex(e.getPoint());
                    list.setSelectedIndex(row);
                    
                    //get the object Name
                    String selectedName = list.getSelectedValue();
                    // Helper method to find object in inventory
                    GameObject obj = findObjectInInventory(selectedName); 
                    
                    if (obj != null) {
                        showInventoryPopup(e.getComponent(), e.getX(), e.getY(), obj);
                    }
                }
            }
        });
     //Listener for Room Objects (Source of Take, Use, Examine)
        mainWindow.getLocationView().getRoomObjectsList().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    JList<String> list = (JList<String>) e.getSource();
                    int row = list.locationToIndex(e.getPoint());
                    list.setSelectedIndex(row);

                    String selectedName = list.getSelectedValue();
                    // Helper to find object in room
                    GameObject obj = findObjectInLocation(selectedName);

                    if (obj != null) {
                        showRoomPopup(e.getComponent(), e.getX(), e.getY(), obj);
                    }
                } else if (SwingUtilities.isLeftMouseButton(e) && pendingSubject != null) {
                    // Handle "Use [Pending] on [Clicked]"
                    String selectedName = ((JList<String>) e.getSource()).getSelectedValue();
                    GameObject target = findObjectInLocation(selectedName);
                    if (target != null) {
                        executeUse(pendingSubject, target);
                        pendingSubject = null; // Reset
                        mainWindow.displayMessage("Action complete.");
                    }
                }
            }
        });
    }
    
    private void wireNavigationListeners() {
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
     * TODO: add javadoc comment
     */
    private void wireSystemListeners() {
        // Access the view via getter
        MenuView menu = mainWindow.getMenuView();

        // New Game
        menu.getNewGameItem().addActionListener(e -> {
            // Logic to restart game
            engine = new GameEngine("data/game.json");
            // initializeGame();
            mainWindow.displayMessage("New game started.");
            mainWindow.enableInput();
        });

        // Quit
        menu.getQuitItem().addActionListener(e -> {
            System.exit(0);
        });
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
    
    /**
     * Helper method to find an object in the current location by name.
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
    
    private void showInventoryPopup(Component invoker, int x, int y, GameObject obj) {
        JPopupMenu popup = new JPopupMenu();
        
        //examine
        JMenuItem examine = new JMenuItem("Examine");
        examine.addActionListener(e -> {
            CommandResult res = engine.examine(obj);
            mainWindow.displayMessage(res.getMessage());
        });

        //drop
        JMenuItem drop = new JMenuItem("Drop");
        drop.addActionListener(e -> executeDrop(obj));
        
        //use
        JMenuItem use = new JMenuItem("Use with...");
        use.addActionListener(e -> {
            pendingSubject = obj;
            mainWindow.displayMessage("Select a target to use " + obj.getName() + " on.");
        });

        popup.add(examine);
        popup.add(use);
        popup.add(drop);
        popup.show(invoker, x, y);
    }

    private void showRoomPopup(Component invoker, int x, int y, GameObject obj) {
        JPopupMenu popup = new JPopupMenu();

        // EXAMINE
        JMenuItem examine = new JMenuItem("Examine");
        examine.addActionListener(e -> {
            CommandResult res = engine.examine(obj);
            mainWindow.displayMessage(res.getMessage());
        });

        // PickUp
        JMenuItem pickUp = new JMenuItem("Pick Up");
        pickUp.addActionListener(e -> executePickUp(obj)); 

        popup.add(examine);
        
        // Only show pickUp if it's movable
        if (!obj.isFixed()) {
            popup.add(pickUp);
        }
        
        popup.show(invoker, x, y);
    }
    
}
