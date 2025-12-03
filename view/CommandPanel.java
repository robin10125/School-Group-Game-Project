package view;

import javax.swing.*;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * File: CommandPanel.java
 * Description: Provides controls for the player to issue commands to the game, such as entering text or clicking buttons.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
 * Eyad Nasser
 */
/** 
 * This class provides a panel of commands for the user to interact with
 */
public class CommandPanel extends JPanel {

	private JButton pickUpButton;
    private JButton inventoryButton;
    private JButton dropButton;
    private JButton talkButton;
    private JButton examineButton;
    private JButton giveButton;    // NEW
    private JButton useButton; // NEW
    
    private List<JButton> allButtons;
    
    // Orange color scheme
    private final Color COLOR_DEFAULT = new Color(255, 165, 0); // Orange
    private final Color COLOR_SELECTED = new Color(255, 140, 0); // Darker orange
    private final Color COLOR_HOVER = new Color(255, 185, 15); // Lighter orange
    private final Color COLOR_PRESSED = new Color(220, 120, 0); // Pressed orange
    private final Color PANEL_BG = new Color(250, 245, 235); // Light beige background
    private final Color TEXT_COLOR = Color.BLACK;
    
    /**
     * Constructs a new CommandPanel and initializes UI controls.
     */
    public CommandPanel() {
        setBackground(PANEL_BG);
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes labels, text field, and buttons used for command entry.
     */
    private void initializeComponents() {
    	
    	allButtons = new ArrayList<>();

        pickUpButton = createButton("Pick Up", "PICKUP");
        inventoryButton = createButton("Inventory", "INVENTORY");
        dropButton = createButton("Drop", "DROP");
        talkButton = createButton("Talk", "TALK");
        examineButton = createButton("Examine", "EXAMINE");
        giveButton = createButton("Give", "GIVE");   // NEW
        useButton = createButton("Use", "USE"); // NEW

    }
    
    /**
     * Returns the inventory button for external access (to open inventory window).
     * @return the inventory button
     */
    public JButton getInventoryButton() {
        return inventoryButton;
    }
    
    /**
     * creates button with simple beige styling to match reference
     * @param label 		the button label
     * @param commandKey	
     */
    private JButton createButton(String label, String commandKey) {
        JButton btn = new JButton(label);
        btn.setActionCommand(commandKey);
        
        // Simple beige button styling - plain rectangles
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setOpaque(true); 
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBackground(COLOR_DEFAULT);
        btn.setForeground(TEXT_COLOR);
        
        // Simple padding
        btn.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // Enhanced hover and interaction listeners
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                //only change to hover color if the button is NOT currently selected
                if (btn.getBackground() != COLOR_SELECTED) {
                    btn.setBackground(COLOR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Only reset to default if the button is NOT currently selected
                if (btn.getBackground() != COLOR_SELECTED) {
                    btn.setBackground(COLOR_DEFAULT);
                }
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                if (btn.getBackground() != COLOR_SELECTED) {
                    btn.setBackground(COLOR_PRESSED);
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                if (btn.getBackground() != COLOR_SELECTED) {
                    btn.setBackground(COLOR_HOVER);
                }
            }
        });
        
        btn.addActionListener(e -> System.out.println("[GUI] Physical Click on: " + label));
        allButtons.add(btn);
        return btn;
    }

    /**
     * Sets up the panel layout and adds controls in a vertical stack.
     */
    private void buildLayout() {
    	setLayout(new BorderLayout());
    	
    	JLabel menuTitle = new JLabel("Menu:");
    	menuTitle.setFont(new Font("Arial", Font.BOLD, 14));
    	menuTitle.setForeground(TEXT_COLOR);
    	menuTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    	add(menuTitle, BorderLayout.NORTH);
    	
    	JPanel buttonsPanel = new JPanel(new GridLayout(7, 1, 5, 5));
    	buttonsPanel.setBackground(PANEL_BG);
    	buttonsPanel.add(pickUpButton);
    	buttonsPanel.add(inventoryButton);
    	buttonsPanel.add(dropButton);
    	buttonsPanel.add(talkButton);
    	buttonsPanel.add(examineButton);
        buttonsPanel.add(useButton); // NEW
        buttonsPanel.add(giveButton); // NEW
    	
    	add(buttonsPanel, BorderLayout.CENTER);
    }
    
    /**
     * Highlights the selected button and resets the others.
     * @param command The ActionCommand of the button to highlight (e.g., "TAKE")
     */
    public void highlightButton(String command) {
        for (JButton btn : allButtons) {
            if (btn.getActionCommand().equals(command)) {
            	System.out.println("Button clicked");
                btn.setBackground(COLOR_SELECTED);
                btn.setForeground(TEXT_COLOR);
                btn.setFont(new Font("Arial", Font.BOLD, 13));
            } else {
            	btn.setBackground(COLOR_DEFAULT);
            	btn.setForeground(TEXT_COLOR);
            	btn.setFont(new Font("Arial", Font.PLAIN, 13));
            	System.out.println("Other Button clicked");
            }
        }
    }

    /**
     * Resets all buttons to their default state.
     */
    public void resetHighlights() {
        for (JButton btn : allButtons) {
        	btn.setBackground(COLOR_DEFAULT);
        	btn.setForeground(TEXT_COLOR);
        	btn.setFont(new Font("Arial", Font.PLAIN, 13));
        }
    }

    /**
     * Attaches an ActionListener that will be triggered when the user clicks the execute button 
     * @param listener the action listener provided by the controller
     */
    public void setCommandListener(ActionListener listener) {
    	System.err.println("!!! COMMAND PANEL LINKED: CONTROLLER IS LISTENING !!!");
    	for (JButton btn : allButtons) {
    		System.out.println(btn.toString());
            // Remove any existing action listeners to prevent duplicates
            for (ActionListener existingListener : btn.getActionListeners()) {
                btn.removeActionListener(existingListener);
            }
            btn.addActionListener(listener);
        }
    }

    /**
     *Enables buttons.
     *
     * @param enabled enables buttons
     */
    public void setInputEnabled(boolean enabled) {
        for (JButton btn : allButtons) {
        	System.out.print("Button Enabled:");
        	System.out.println(btn.toString());
            btn.setEnabled(enabled);
        }
    }
}
