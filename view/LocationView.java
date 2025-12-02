package view;

import domain.Location;
import domain.Connection;
import domain.GameObject;
import domain.Character;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;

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

    
	private JPanel imagePanel;
	private Image currentImage;
	
	private JLabel nameLabel;
    private JTextArea descriptionArea;
    
    private JPanel exitsPanel;
    private JList<String> roomObjectsList;
    private ActionListener navigationListener;
    
    private int hoveredIndex = -1;
    
    private final Color BTN_DEFAULT = Color.LIGHT_GRAY;
    private final Color BTN_HOVER = Color.CYAN;
    private final Color LIST_HOVER = new Color(230, 240, 255); 
    
    /**
     * Constructs a new LocationView and initializes UI components.
     */
    public LocationView() {
        initializeComponents();
        buildLayout();
        setupListHover();
    }

    /**
     * Initializes Swing controls used to display location data.
     */
    private void initializeComponents() {
        
    	nameLabel = new JLabel("Location");
    	
    	imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (currentImage != null) {
                    // Draw the image scaled to the exact size of the panel
                    g.drawImage(currentImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Placeholder if no image
                    g.setColor(Color.LIGHT_GRAY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setColor(Color.BLACK);
                    g.drawString("[No Image]", getWidth()/2 - 30, getHeight()/2);
                }
            }
        };
        imagePanel.setPreferredSize(new Dimension(400, 300)); // Default size
        imagePanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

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
        centerPanel.add(imagePanel, BorderLayout.CENTER);
        centerPanel.add(new JScrollPane(descriptionArea), BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(exitsPanel, BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(roomObjectsList), BorderLayout.CENTER); // Lists items in room
        add(bottomPanel, BorderLayout.SOUTH);
        
    }
    
    /**
     * Configures the JList to track mouse movement and render the hover color.
     */
    private void setupListHover() {
        // Track mouse movement
        roomObjectsList.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = roomObjectsList.locationToIndex(e.getPoint());
                if (index != hoveredIndex) {
                    hoveredIndex = index;
                    roomObjectsList.repaint();
                }
            }
        });

        // Reset when mouse leaves
        roomObjectsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredIndex = -1;
                roomObjectsList.repaint();
            }
        });

        // Render the background color
        roomObjectsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (isSelected) {
                    c.setBackground(Color.YELLOW);
                } else if (index == hoveredIndex) {
                    c.setBackground(LIST_HOVER);
                } else {
                    c.setBackground(Color.WHITE);
                }
                c.setForeground(Color.BLACK);
                return c;
            }
        });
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
        
        String path = location.getImagePath();
        currentImage = null; // Reset
        
        if (path != null && !path.isEmpty()) {
            //load image (using ImageIcon)
        	ImageIcon icon = new ImageIcon(path);
        	if (icon.getIconWidth() > 0) {
                currentImage = icon.getImage();
            } else {
                System.err.println("Could not load image at: " + path);
            }
        }
        imagePanel.repaint();
        
        exitsPanel.removeAll();
        for (Connection conn : location.getConnections()) {
            String label = conn.getLabel();

            // Capitalizes Directional Word
            if (label != null && label.length() > 0) {
                label = label.substring(0, 1).toUpperCase() + label.substring(1);
            }

         // Try to get the resolved Location, fall back to the stored name
        String destName = (conn.getDestination() != null)
                ? conn.getDestination().getName()
                : conn.getDestinationName();

        JButton btn = new JButton(label + " to " + destName);
            // Store the connection object in the button so Controller can read it
            btn.putClientProperty("connection", conn); 
            btn.addActionListener(navigationListener);
            
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setBackground(BTN_DEFAULT);
            
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { btn.setBackground(BTN_HOVER); }
                public void mouseExited(MouseEvent e) { btn.setBackground(BTN_DEFAULT); }
            });
            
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
     * Return the list component showing all objects and characters in the current location.
     * 
     * @return
     */
    public JList<String> getRoomObjectsList() {
        return roomObjectsList;
    }
    
}
