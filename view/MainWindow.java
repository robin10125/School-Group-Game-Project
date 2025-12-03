package view;

import application.GameState;

import javax.swing.*;
import java.awt.*;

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
        headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(255, 193, 7),  // Brighter gold
                    0, getHeight(), new Color(218, 165, 32)  // Darker gold
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(184, 134, 11)), // Bottom border
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        
        // Left side - Location name
        JPanel leftHeader = new JPanel(new BorderLayout());
        leftHeader.setOpaque(false);
        // Split Location label - "Location:" bold, name not bold
        JPanel locationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        locationPanel.setOpaque(false);
        JLabel locationPrefix = new JLabel("📍 Location: ");
        locationPrefix.setFont(new Font("Segoe UI", Font.BOLD, 17));
        locationPrefix.setForeground(new Color(30, 30, 30));
        locationHeaderLabel = new JLabel("");
        locationHeaderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        locationHeaderLabel.setForeground(new Color(50, 50, 50));
        locationPanel.add(locationPrefix);
        locationPanel.add(locationHeaderLabel);
        leftHeader.add(locationPanel, BorderLayout.WEST);
        headerPanel.add(leftHeader, BorderLayout.WEST);
        
        // Right side - Turns
        rightHeaderPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightHeaderPanel.setOpaque(false);
        headerPanel.add(rightHeaderPanel, BorderLayout.EAST);
    }
    
    /**
     * Creates the exit button with modern styling.
     */
    private void createExitButton() {
        exitButton = new JButton("Exit") {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int arc = 12;
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(150, 0, 0));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(200, 20, 20));
                } else {
                    g2d.setColor(new Color(180, 10, 0));
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2d.setColor(new Color(140, 0, 0));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        exitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        exitButton.setForeground(Color.WHITE);
        exitButton.setOpaque(false);
        exitButton.setBorderPainted(false);
        exitButton.setFocusPainted(false);
        exitButton.setContentAreaFilled(false);
        exitButton.setPreferredSize(new Dimension(140, 50));
        exitButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        exitButton.addActionListener(e -> System.exit(0));
    }

    /**
     * Creates Panels for each subview
     */
    private JPanel createCard(JComponent inner) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 0, 0, 15));
                g2d.fillRoundRect(3, 3, getWidth() - 6, getHeight() - 6, 8, 8);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 8, 8);
                g2d.setColor(new Color(226, 232, 240));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 8, 8);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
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
        final JPanel descStrip = new JPanel(new BorderLayout());
        descStrip.setBackground(new Color(255, 251, 245)); // Slightly lighter beige
        descStrip.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(240, 235, 225)),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        locationDescriptionLabel = new JLabel("");
        locationDescriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        locationDescriptionLabel.setForeground(new Color(60, 60, 60));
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
        final JPanel turnsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        turnsPanel.setOpaque(false);
        final JLabel turnsPrefix = new JLabel("⏱ Turns: ");
        turnsPrefix.setFont(new Font("Segoe UI", Font.BOLD, 17));
        turnsPrefix.setForeground(new Color(30, 30, 30));
        final JLabel turnsValue = new JLabel(state.getTurnsTaken() + " / " + state.getTurnLimit());
        turnsValue.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        turnsValue.setForeground(new Color(50, 50, 50));
        turnsPanel.add(turnsPrefix);
        turnsPanel.add(turnsValue);
        rightHeaderPanel.add(turnsPanel);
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
