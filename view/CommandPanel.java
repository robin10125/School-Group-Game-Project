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
    private JButton giveButton;
    private JButton useButton;
    
    private List<JButton> allButtons;
    
    private final Color COLOR_DEFAULT = new Color(255, 165, 0); // Orange
    private final Color COLOR_SELECTED = new Color(255, 140, 0); // Darker orange
    private final Color COLOR_HOVER = new Color(255, 200, 50); // Lighter orange
    private final Color COLOR_PRESSED = new Color(220, 120, 0); // Pressed orange
    private final Color PANEL_BG = new Color(250, 245, 235); // Light beige background
    private final Color TEXT_COLOR = new Color(30, 30, 30);
    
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
        final JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color currentBg = (Color) getClientProperty("bgColor");
                if (currentBg == null) {
                    currentBg = COLOR_DEFAULT;
                }
                
                // Draw shadow
                g2d.setColor(new Color(0, 0, 0, 20));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 10, 10);
                
                // Draw button background
                g2d.setColor(currentBg);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 10, 10);
                
                // Draw border
                g2d.setColor(new Color(Math.max(0, currentBg.getRed() - 30), 
                                     Math.max(0, currentBg.getGreen() - 30), 
                                     Math.max(0, currentBg.getBlue() - 30)));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 10, 10);
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        btn.setActionCommand(commandKey);

        // Simple beige button styling - plain rectangles
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(TEXT_COLOR);
        
        // Simple padding
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.setPreferredSize(new Dimension(0, 45));

        // Enhanced hover and interaction listeners
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                final JButton button = (JButton) e.getSource();
                final Color current = (Color) button.getClientProperty("bgColor");
                //only change to hover color if the button is NOT currently selected
                if (current == null || !current.equals(COLOR_SELECTED)) {
                    button.putClientProperty("bgColor", COLOR_HOVER);
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                final JButton button = (JButton) e.getSource();
                final Color current = (Color) button.getClientProperty("bgColor");
                // Only reset to default if the button is NOT currently selected
                if (current == null || !current.equals(COLOR_SELECTED)) {
                    button.putClientProperty("bgColor", COLOR_DEFAULT);
                    button.repaint();
                }
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                final JButton button = (JButton) e.getSource();
                final Color current = (Color) button.getClientProperty("bgColor");
                if (current == null || !current.equals(COLOR_SELECTED)) {
                    button.putClientProperty("bgColor", COLOR_PRESSED);
                    button.repaint();
                }
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                final JButton button = (JButton) e.getSource();
                final Color current = (Color) button.getClientProperty("bgColor");
                if (current == null || !current.equals(COLOR_SELECTED)) {
                    button.putClientProperty("bgColor", COLOR_HOVER);
                    button.repaint();
                }
            }
        });
        
        btn.putClientProperty("bgColor", COLOR_DEFAULT);
        
        btn.addActionListener(e -> System.out.println("[GUI] Physical Click on: " + label));
        allButtons.add(btn);
        return btn;
    }

    /**
     * Sets up the panel layout and adds controls in a vertical stack.
     */
    private void buildLayout() {
    	setLayout(new BorderLayout());
    	
    	JLabel menuTitle = new JLabel("🎮 Menu:");
    	menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
    	menuTitle.setForeground(new Color(40, 40, 40));
    	menuTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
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
                btn.putClientProperty("bgColor", COLOR_SELECTED);
                btn.setForeground(TEXT_COLOR);
                btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
                btn.repaint();
            } else {
                btn.putClientProperty("bgColor", COLOR_DEFAULT);
            	btn.setForeground(TEXT_COLOR);
            	btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            	btn.repaint();
            	System.out.println("Other Button clicked");
            }
        }
    }

    /**
     * Resets all buttons to their default state.
     */
    public void resetHighlights() {
        for (JButton btn : allButtons) {
            btn.putClientProperty("bgColor", COLOR_DEFAULT);
        	btn.setForeground(TEXT_COLOR);
        	btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        	btn.repaint();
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
