package view;

import application.GameState;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;

/**
 * File: MainWindow.java
 * Description: 
 * Top-level application window for the point-and-click adventure game.
 * Hosts all subviews such as location, inventory, messages, commands, and turn counter.
 * Authors: 
 * Robin Hylands 
 * 
 */
/** 
 * The MainWindow is responsible for arranging and updating the various view
 * components, and for exposing convenience methods used by the controller
 * to refresh the interface.
 */
public class MainWindow extends JFrame {

    private LocationView locationView;
    private InventoryView inventoryView;
    private MessagePanel messagePanel;
    private CommandPanel commandPanel;
    private TurnCounterView turnCounterView;
    private MenuView menuView;

    /**
     * Constructs the main application window and initializes
     * all view components.
     *
     * @param title the title to display in the window frame
     */
    public MainWindow(String title) {
        super(title);
        initializeComponents();
        buildLayout();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1000, 700));
        pack();
        setLocationRelativeTo(null);
    }

    /**
     * Initializes all subviews used by the main window.
     */
    private void initializeComponents() {
        locationView = new LocationView();
        inventoryView = new InventoryView();
        messagePanel = new MessagePanel();
        commandPanel = new CommandPanel();
        turnCounterView = new TurnCounterView();
        menuView = new MenuView();
        this.setJMenuBar(menuView);
    }

    /**
     * Arranges the subviews within the main window using standard
     * Swing layout managers.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, locationView, inventoryView);
        
        // 1. Set the weight (0.75 means 75% of extra space goes to the Left/Top component)
        splitPane.setResizeWeight(0.75);
        
        // 2. Remove the border/divider look to make it look seamless
        splitPane.setDividerSize(5); 
        splitPane.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        
        // 3. Optional: Lock the divider so user can't drag it (remove if you want dragging)
        splitPane.setEnabled(false);

        // Add the split pane to the center
        add(splitPane, BorderLayout.CENTER);
        // ----------------------

        add(messagePanel, BorderLayout.SOUTH);
        add(commandPanel, BorderLayout.NORTH);
        add(turnCounterView, BorderLayout.EAST);
    }

    /**
     * Refreshes the visual components of the window using the
     * current game state.
     *
     * @param state the GameState containing current world and player info
     */
    public void refresh(GameState state) {
        locationView.updateLocation(state.getCurrentLocation());
        inventoryView.updateInventory(state.getInventory());
        turnCounterView.updateTurns(state.getTurnsTaken(), state.getTurnLimit());
        repaint();
    }

    /**
     * Displays a message to the player in the message panel.
     *
     * @param message text to display
     */
    public void displayMessage(String message) {
        messagePanel.showMessage(message);
    }

    /**
     * Disables user input components when the game is finished or
     * an unrecoverable error occurs.
     */
    public void disableInput() {
        commandPanel.setInputEnabled(false);
    }

    /**
     * Enables user input components, usually at the start of the game
     * or after a reset.
     */
    public void enableInput() {
        commandPanel.setInputEnabled(true);
    }

    /**
     * Resets the window to a clean state, clearing messages and
     * re-enabling input.
     */
    public void reset() {
        messagePanel.clear();
        enableInput();
    }

    /**
     * Returns the command panel, allowing the controller to attach event listeners.
     *
     * @return the CommandPanel instance
     */
    public CommandPanel getCommandPanel() {
        return commandPanel;
    }
    
    /**
     * Returns the location view, allowing the controller to attach event listeners
     *
     * @return the LocatioView instance
     */
    public LocationView getLocationView() {
        return locationView;
    }
    
    /**
     * Returns the message panel, allowing the controller to attach event listeners.
     *
     * @return the MessagePanel instance
     */
    public MessagePanel getMesssagePanel() {
        return messagePanel;
    }
    
    /**
     * Returns the inventory view, allowing the controller to attach event listeners.
     *
     * @return the InventoryView instance
     */
    public InventoryView getInventoryView() {
        return inventoryView;
    }
    
    /**
     * Returns the turn counter view, allowing the controller to attach event listeners.
     *
     * @return the TurnCounterView instance
     */
    public TurnCounterView getTurnCounterView() {
        return turnCounterView;
    }
    
    /**
     * Returns the menu view, allowing the controller to attach event listeners.
     *
     * @return the MenuView instance
     */
    public MenuView getMenuView() {
        return menuView;
    }
}
