package view;

import domain.Location;
import domain.Connection;
import domain.GameObject;
import domain.Character;

import javax.swing.*;
import java.awt.*;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;

/**
 * File: LocationView.java
 * Description: Displays the current location, including its name and description, and optionally an image in the future.
 * Authors: 
 * Robin Hylands 
 * 
 */
/** 
 * The LocationView is a simple Swing panel that updates whenever the
 * player moves to a new location in the world.
 */
public class LocationView extends JPanel {

    
	private JLabel imageLabel;
	private JLabel nameLabel;
    private JTextArea descriptionArea;
    
    private JPanel exitsPanel;
    private JList<String> roomObjectsList;
    private ActionListener navigationListener;
    /**
     * Constructs a new LocationView and initializes UI components.
     */
    public LocationView() {
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes Swing controls used to display location data.
     */
    private void initializeComponents() {
        
    	nameLabel = new JLabel("Location");
    	
    	imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(JLabel.CENTER);
        imageLabel.setPreferredSize(new Dimension(400, 300)); // Set a fixed size
        imageLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        descriptionArea = new JTextArea(4, 30); // Reduced height
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
    	
        exitsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        roomObjectsList = new JList<>();
    }

    /**
     * Sets up the panel layout and adds components.
     */
    private void buildLayout() {
        
    	setLayout(new BorderLayout());
        
    	add(nameLabel, BorderLayout.NORTH);
        
    	JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(imageLabel, BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(descriptionArea), BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(exitsPanel, BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(roomObjectsList), BorderLayout.CENTER); // Lists items in room
        add(bottomPanel, BorderLayout.SOUTH);
        
    }
    
    /**
     * Set naviagation listener
     * 
     * @param listener
     */
    public void setNavigationListener(ActionListener listener) {
        this.navigationListener = listener;
    }

    /**
     * Updates the panel to display the given location's information.
     *
     * @param location the current location in the game world
     */
    public void updateLocation(Location location) {
        if (location == null) return;
        
        nameLabel.setText(location.getName());
        descriptionArea.setText(location.getDescription());
        
        if (location.getImagePath() != null && !location.getImagePath().isEmpty()) {
            //load image (using ImageIcon)
            imageLabel.setIcon(new ImageIcon(location.getImagePath())); 
        } else {
            imageLabel.setIcon(null);
            imageLabel.setText("[No Image]");
        }
        
        exitsPanel.removeAll();
        for (Connection conn : location.getConnections()) {
        	JButton btn = new JButton(conn.getLabel());
            // Store the connection object in the button so Controller can read it
            btn.putClientProperty("connection", conn); 
            btn.addActionListener(navigationListener);
            exitsPanel.add(btn);
        }
        
        exitsPanel.revalidate();
        exitsPanel.repaint();
        
        DefaultListModel<String> model = new DefaultListModel<>();
        for (Character c : location.getCharacters()) {
            model.addElement("[NPC] " + c.getName());
        }
        for (GameObject obj : location.getObjects()) {
            model.addElement(obj.getName());
        }
        roomObjectsList.setModel(model);
    }
    
    /**
     * TODO: Add comment
     * 
     * @return
     */
    public JList<String> getRoomObjectsList() {
        return roomObjectsList;
    }
    
}
