package view;

import application.GameState;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * File: MainWindow.java
 * Description: 
 * Top-level application window for the point-and-click adventure game.
 * Hosts all subviews such as location, inventory, messages, commands, and turn counter.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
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
    
    // New header components
    private JPanel headerPanel;
    private JLabel locationHeaderLabel;
    private JLabel locationDescriptionLabel;
    private JPanel rightHeaderPanel;
    private JButton exitButton;

    /**
     * Constructs the main application window and initializes
     * all view components.
     *
     * @param title the title to display in the window frame
     */
    public MainWindow(String title) {
        super(title);
        applyModernLookAndFeel();
        initializeComponents();
        buildLayout();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1600, 1000));
        pack();
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(250, 245, 235)); // Light beige background
    }
    
    /**
     * Applies modern styling to the Swing look and feel.
     */
    private void applyModernLookAndFeel() {
        try {
            // Set beige color scheme
            UIManager.put("Panel.background", new Color(250, 245, 235));
            UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
            UIManager.put("ScrollBar.width", 12);
        } catch (Exception e) {
            // If setting fails, continue with default look
        }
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
        
        // Initialize header components
        createHeaderPanel();
        createExitButton();
    }
    
    /**
     * Creates the top header panel with location and turns info.
     */
    private void createHeaderPanel() {
        headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(218, 165, 32)); // Gold/orange color
        
        // Left side - Location name
        JPanel leftHeader = new JPanel(new BorderLayout());
        leftHeader.setBackground(new Color(218, 165, 32));
        leftHeader.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        // Split Location label - "Location:" bold, name not bold
        JPanel locationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        locationPanel.setBackground(new Color(218, 165, 32));
        JLabel locationPrefix = new JLabel("Location: ");
        locationPrefix.setFont(new Font("Arial", Font.BOLD, 16));
        locationPrefix.setForeground(Color.BLACK);
        locationHeaderLabel = new JLabel("");
        locationHeaderLabel.setFont(new Font("Arial", Font.PLAIN, 16)); // Not bold
        locationHeaderLabel.setForeground(Color.BLACK);
        locationPanel.add(locationPrefix);
        locationPanel.add(locationHeaderLabel);
        leftHeader.add(locationPanel, BorderLayout.WEST);
        headerPanel.add(leftHeader, BorderLayout.WEST);
        
        // Right side - Turns
        rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeaderPanel.setBackground(new Color(218, 165, 32));
        rightHeaderPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        headerPanel.add(rightHeaderPanel, BorderLayout.EAST);
    }
    
    /**
     * Creates the exit button with reddish-brown styling.
     */
    private void createExitButton() {
        exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Arial", Font.BOLD, 18));
        exitButton.setBackground(new Color(180, 10, 0, 255)); // Reddish-brown
        exitButton.setForeground(Color.WHITE);
        exitButton.setOpaque(true);
        exitButton.setBorderPainted(false);
        exitButton.setFocusPainted(false);
        exitButton.setPreferredSize(new Dimension(150, 60));
        exitButton.addActionListener(e -> System.exit(0));
    }

    /**
     * Creates Panels for each subview
     */
    private JPanel createCard(JComponent inner) {
    JPanel card = new JPanel(new BorderLayout());
    card.setBackground(new Color(255, 255, 255));
    card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));
    card.add(inner, BorderLayout.CENTER);
    return card;
    }

    /**
     * Arranges the subviews within the main window using standard
     * Swing layout managers.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(250, 245, 235));

        // Top header
        add(headerPanel, BorderLayout.NORTH);
        
        // Location description strip (below header)
        JPanel descStrip = new JPanel(new BorderLayout());
        descStrip.setBackground(new Color(250, 245, 235)); // Light beige
        descStrip.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        locationDescriptionLabel = new JLabel("");
        locationDescriptionLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        locationDescriptionLabel.setForeground(Color.BLACK);
        descStrip.add(locationDescriptionLabel, BorderLayout.WEST);
        
        // Main content area - split into left menu, center game, right info
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(new Color(250, 245, 235));
        
        // Left panel - Command menu (vertical) - centered to align with image
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(250, 245, 235));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        leftPanel.setPreferredSize(new Dimension(180, 0));
        
        // Center the command panel vertically to align with image
        JPanel commandWrapper = new JPanel(new BorderLayout());
        commandWrapper.setBackground(new Color(250, 245, 235));
        commandWrapper.add(createCard(commandPanel), BorderLayout.NORTH);
        leftPanel.add(commandWrapper, BorderLayout.CENTER);
        mainContent.add(leftPanel, BorderLayout.WEST);
        
        // Center - Game image display
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(250, 245, 235));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centerPanel.add(createCard(locationView), BorderLayout.CENTER);
        mainContent.add(centerPanel, BorderLayout.CENTER);
        
        // Right panel - Inventory and Next Locations
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(250, 245, 235));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        rightPanel.setPreferredSize(new Dimension(250, 0));
        
        // Create vertical split for inventory and exits
        JPanel inventoryWrapper = new JPanel(new BorderLayout());
        inventoryWrapper.setBackground(new Color(250, 245, 235));
        inventoryWrapper.add(createCard(inventoryView), BorderLayout.CENTER);
        
        // Next Locations panel - get from LocationView
        JPanel exitsWrapper = locationView.getExitsPanelForRightSide();
        JPanel exitsCard = createCard(exitsWrapper);

        JSplitPane rightSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, inventoryWrapper, exitsCard);
        rightSplit.setResizeWeight(0.5);
        rightSplit.setDividerSize(3);
        rightSplit.setEnabled(false);
        rightSplit.setBorder(BorderFactory.createEmptyBorder());
        
        rightPanel.add(rightSplit, BorderLayout.CENTER);
        mainContent.add(rightPanel, BorderLayout.EAST);
        
        // Create a container that includes description strip and main content
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(new Color(250, 245, 235));
        contentWrapper.add(descStrip, BorderLayout.NORTH);
        contentWrapper.add(mainContent, BorderLayout.CENTER);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(contentWrapper, BorderLayout.CENTER);

        // Bottom - Output Log and Exit button
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(new Color(250, 245, 235));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JPanel logCard = createCard(messagePanel);
        bottomPanel.add(logCard, BorderLayout.CENTER);
        
        JPanel exitWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        exitWrapper.setBackground(new Color(250, 245, 235));
        exitWrapper.add(exitButton);
        bottomPanel.add(exitWrapper, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);

    }

    /**
     * Refreshes the visual components of the window using the
     * current game state.
     *
     * @param state the GameState containing current world and player info
     */
    public void refresh(GameState state) {
        locationView.updateLocation(state.getCurrentLocation());
        inventoryView.updateLocationObjects(state.getCurrentLocation()); // Show location objects, not inventory
        turnCounterView.updateTurns(state.getTurnsTaken(), state.getTurnLimit());
        
        // Update header - location name only (prefix is already in the label)
        if (state.getCurrentLocation() != null) {
            locationHeaderLabel.setText(state.getCurrentLocation().getName());

            String desc = state.getCurrentLocation().getDescription();

            locationDescriptionLabel.setText("<html><div style='width: 1100px;'>" + desc + "</div></html>");
        }
        
        // Update turns in header
        rightHeaderPanel.removeAll();
        JLabel turnsLabel = new JLabel("Turns: " + state.getTurnsTaken() + " / " + state.getTurnLimit());
        turnsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        turnsLabel.setForeground(Color.BLACK);
        rightHeaderPanel.add(turnsLabel);
        rightHeaderPanel.revalidate();
        rightHeaderPanel.repaint();
        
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
