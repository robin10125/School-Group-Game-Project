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
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * File: LocationView.java
 * Description: Displays the current location, including its name and description, and optionally an image in the future.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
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
    
    // Panel for right side exits
    private JPanel rightSideExitsPanel;
    
    private int hoveredIndex = -1;
    
    // Beige color scheme to match reference
    private final Color LIST_HOVER = new Color(241, 245, 249); // Light slate
    private final Color LIST_SELECTED = new Color(59, 130, 246); // Blue
    private final Color PANEL_BG = new Color(255, 255, 255); // White for image panel - matches reference
    private final Color BORDER_COLOR = new Color(226, 232, 240); // Light border 
    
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
        setBackground(PANEL_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
    	nameLabel = new JLabel("Location");
    	nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    	nameLabel.setForeground(new Color(30, 41, 59)); // Dark slate
    	nameLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
    	
    	imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fill background first
                g2d.setColor(new Color(241, 245, 249));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                if (currentImage != null) {
                    int imgWidth = currentImage.getWidth(this);
                    int imgHeight = currentImage.getHeight(this);
                    
                    if (imgWidth > 0 && imgHeight > 0) {
                        // Calculate aspect ratios
                        double imgAspect = (double) imgWidth / imgHeight;
                        double panelAspect = (double) getWidth() / getHeight();
                        
                        int drawWidth, drawHeight;
                        int x = 0, y = 0;
                        
                        // Scale image maintaining aspect ratio
                        if (imgAspect > panelAspect) {
                            // Image is wider - fit to width
                            drawWidth = getWidth();
                            drawHeight = (int) (getWidth() / imgAspect);
                            y = (getHeight() - drawHeight) / 2; // Center vertically
                        } else {
                            // Image is taller - fit to height
                            drawHeight = getHeight();
                            drawWidth = (int) (getHeight() * imgAspect);
                            x = (getWidth() - drawWidth) / 2; // Center horizontally
                        }
                        
                        // Draw image centered with proper aspect ratio
                        g2d.drawImage(currentImage, x, y, drawWidth, drawHeight, this);
                    }
                } else {
                    // Modern placeholder if no image
                    g2d.setColor(new Color(148, 163, 184));
                    g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    FontMetrics fm = g2d.getFontMetrics();
                    String text = "[No Image]";
                    int x = (getWidth() - fm.stringWidth(text)) / 2;
                    int y = (getHeight() + fm.getAscent()) / 2;
                    g2d.drawString(text, x, y);
                }
            }
        };
        imagePanel.setOpaque(true); // Ensure panel paints its background
        imagePanel.setPreferredSize(new Dimension(600, 450)); // Larger preferred size
        imagePanel.setMinimumSize(new Dimension(400, 300));
        imagePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        imagePanel.setBackground(Color.WHITE); // White background to match reference

        descriptionArea = new JTextArea(3, 30);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descriptionArea.setForeground(new Color(51, 65, 85));
        descriptionArea.setBackground(PANEL_BG);
        descriptionArea.setPreferredSize(new Dimension(0, 80)); // Fixed height for description
        descriptionArea.setMinimumSize(new Dimension(0, 60));
        descriptionArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10),
            BorderFactory.createLineBorder(BORDER_COLOR, 1)
        ));
        
        exitsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        exitsPanel.setBackground(PANEL_BG);
        exitsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            "Exits",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(71, 85, 105)
        ));
        
        roomObjectsList = new JList<>();
        roomObjectsList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roomObjectsList.setBackground(PANEL_BG);
        roomObjectsList.setSelectionBackground(LIST_SELECTED);
        roomObjectsList.setSelectionForeground(Color.WHITE);
    }

    /**
     * Sets up the panel layout and adds components.
     * Now just shows the central image display.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(PANEL_BG);
        
        // Just the image panel - fills the entire center area
        add(imagePanel, BorderLayout.CENTER);
        
        // Create right side exits panel
        rightSideExitsPanel = new JPanel(new BorderLayout());
        rightSideExitsPanel.setBackground(new Color(250, 245, 235)); // Light beige
        rightSideExitsPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }
    
    /**
     * Returns the exits panel for the right side of the screen.
     * @return JPanel containing the exits list
     */
    public JPanel getExitsPanelForRightSide() {
        return rightSideExitsPanel;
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

        // Render the background color with modern styling
        roomObjectsList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                if (isSelected) {
                    c.setBackground(LIST_SELECTED);
                    c.setForeground(Color.WHITE);
                    setFont(new Font("Segoe UI", Font.BOLD, 13));
                } else if (index == hoveredIndex) {
                    c.setBackground(LIST_HOVER);
                    c.setForeground(new Color(30, 41, 59));
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                } else {
                    c.setBackground(PANEL_BG);
                    c.setForeground(new Color(51, 65, 85));
                    setFont(new Font("Segoe UI", Font.PLAIN, 13));
                }
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(5, 10, 5, 10),
                    BorderFactory.createEmptyBorder()
                ));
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
        
        // Update exits panel for right side - show as square buttons
        rightSideExitsPanel.removeAll();
        
        JLabel exitsTitle = new JLabel("Next Locations:");
        exitsTitle.setFont(new Font("Arial", Font.BOLD, 14));
        exitsTitle.setForeground(Color.BLACK);
        exitsTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        rightSideExitsPanel.add(exitsTitle, BorderLayout.NORTH);
        
        // Create panel for square buttons
        JPanel exitsButtonsPanel = new JPanel(new GridLayout(0, 1, 5, 5)); // 2 columns, auto rows
        exitsButtonsPanel.setBackground(Color.WHITE);
        exitsButtonsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Create square buttons for each connection
        for (Connection conn : location.getConnections()) {

            // 1) Direction Label
            String dir = conn.getLabel();
            if (dir != null) {
                dir = dir.toUpperCase();
            } else {
                dir = "";
            }

            // 2) Destination Name
            Location dest = conn.getDestination();
            String destName = (dest != null)
                    ? dest.getName()
                    : conn.getDestinationName();

            // 3) Final Button Text
            JButton exitBtn = new JButton(dir + " to " + destName);
            exitBtn.setFont(new Font("Arial", Font.PLAIN, 13));
            exitBtn.setOpaque(true);
            exitBtn.setBorderPainted(true);
            exitBtn.setFocusPainted(false);
            exitBtn.setBackground(new Color(255, 165, 0)); // Orange
            exitBtn.setForeground(Color.BLACK);
            
            // Make it square - preferred size
            Dimension btnSize = new Dimension(80, 80);
            exitBtn.setPreferredSize(btnSize);
            exitBtn.setMinimumSize(btnSize);
            exitBtn.setMaximumSize(btnSize);
            
            // Store connection for navigation
            exitBtn.putClientProperty("connection", conn);
            
            // Add hover effects
            exitBtn.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    exitBtn.setBackground(new Color(255, 185, 15)); // Lighter orange
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    exitBtn.setBackground(new Color(255, 165, 0)); // Orange
                }
                @Override
                public void mousePressed(MouseEvent e) {
                    exitBtn.setBackground(new Color(220, 120, 0)); // Darker orange
                }
                @Override
                public void mouseReleased(MouseEvent e) {
                    exitBtn.setBackground(new Color(255, 185, 15)); // Lighter orange
                }
            });
            
            // Add navigation listener
            if (navigationListener != null) {
                exitBtn.addActionListener(navigationListener);
            }
            
            exitsButtonsPanel.add(exitBtn);
        }
        
        JScrollPane exitsScroll = new JScrollPane(exitsButtonsPanel);
        exitsScroll.setBorder(BorderFactory.createEmptyBorder());
        exitsScroll.getViewport().setBackground(Color.WHITE);
        rightSideExitsPanel.add(exitsScroll, BorderLayout.CENTER);
        
        rightSideExitsPanel.revalidate();
        rightSideExitsPanel.repaint();
        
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
     * Returns display of all objects and NPCs in current location
     *
     * @return
     */
    public JList<String> getRoomObjectsList() {
        return roomObjectsList;
    }

}
