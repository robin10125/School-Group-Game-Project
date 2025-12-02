package view;

import javax.swing.JPanel;
import javax.swing.JButton;

import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Color;

import java.util.ArrayList;
import java.util.List;

/**
 * File: CommandPanel.java
 * Description: Provides controls for the player to issue commands to the game, such as entering text or clicking buttons.
 * Authors: 
 * Robin Hylands 
 * 
 */
/** 
 * This class provides a panel of commands for the user to interact with
 */
public class CommandPanel extends JPanel {

	private JButton pickUpButton;
    private JButton dropButton;
    private JButton useButton;
    private JButton giveButton;
    private JButton examineButton;
    private JButton talkButton;
    
    private List<JButton> allButtons;
    
    private final Color COLOR_DEFAULT = Color.LIGHT_GRAY;
    private final Color COLOR_SELECTED = Color.YELLOW;
    private final Color COLOR_HOVER = Color.CYAN; // Color when mouse is over
    
    /**
     * Constructs a new CommandPanel and initializes UI controls.
     */
    public CommandPanel() {
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes labels, text field, and buttons used for command entry.
     */
    private void initializeComponents() {
    	
    	allButtons = new ArrayList<>();

        pickUpButton = createButton("Pick Up", "PICKUP");
        dropButton = createButton("Drop", "DROP");
        useButton = createButton("Use", "USE");
        giveButton = createButton("Give", "GIVE");
        examineButton = createButton("Examine", "EXAMINE");
        talkButton = createButton("Talk", "TALK");
    }
    
    /**
     * creates button
     * @param label 		the button label
     * @param commandKey	
     */
    private JButton createButton(String label, String commandKey) {
        JButton btn = new JButton(label);
        btn.setActionCommand(commandKey); 
        
        btn.setOpaque(true); 
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBackground(COLOR_DEFAULT); 

        //hover listener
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
        });
        
        btn.addActionListener(e -> System.out.println("[GUI] Physical Click on: " + label));
        allButtons.add(btn);
        return btn;
    }

    /**
     * Sets up the panel layout and adds controls in a horizontal line.
     */
    private void buildLayout() {
    	
    	setLayout(new GridLayout(1, 6, 5, 5));
    	add(pickUpButton);
        add(dropButton);
        add(useButton);
        add(giveButton);
        add(examineButton);
        add(talkButton);
    }
    
    /**
     * Highlights the selected button and resets the others.
     * @param command The ActionCommand of the button to highlight (e.g., "TAKE")
     */
    public void highlightButton(String command) {
        for (JButton btn : allButtons) {
            if (btn.getActionCommand().equals(command)) {
            	System.out.println("Button clicked");
                btn.setBackground(Color.YELLOW);
            } else {
            	btn.setBackground(Color.LIGHT_GRAY);
            	System.out.println("Other Button clicked");
            }
        }
    }

    /**
     * Resets all buttons to their default state.
     */
    public void resetHighlights() {
        for (JButton btn : allButtons) {
        	btn.setBackground(Color.LIGHT_GRAY);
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
