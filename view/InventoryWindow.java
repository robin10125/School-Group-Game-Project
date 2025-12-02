package view;

import domain.Inventory;
import domain.GameObject;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * File: InventoryWindow.java
 * Description: Displays a dedicated window showing the player's inventory with a better view of items.
 * Authors: 
 * Robin Hylands 
 * 
 */
/**
 * InventoryWindow provides a dedicated GUI window for viewing inventory items in detail.
 */
public class InventoryWindow extends JFrame {

    private JPanel itemsPanel;
    private Inventory currentInventory;
    private Runnable onCloseCallback; // Callback when window closes

    /**
     * Constructs a new InventoryWindow.
     */
    public InventoryWindow() {
        super("Inventory");
        initializeComponents();
        buildLayout();
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setPreferredSize(new Dimension(700, 800));
        setMinimumSize(new Dimension(600, 700));
        setLocationRelativeTo(null);
        setResizable(true);
        
        // Add window listener to detect when window closes
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (onCloseCallback != null) {
                    onCloseCallback.run();
                }
            }
            @Override
            public void windowDeactivated(java.awt.event.WindowEvent e) {
                // Also trigger when window loses focus (is hidden)
                if (!isVisible() && onCloseCallback != null) {
                    onCloseCallback.run();
                }
            }
        });
    }

    /**
     * Initializes UI components.
     */
    private void initializeComponents() {
        getContentPane().setBackground(new Color(250, 245, 235)); // Light beige
        
        itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBackground(new Color(255, 255, 255));
        itemsPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 195, 185), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
    }

    /**
     * Sets up the window layout.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        
        // Title
        JLabel titleLabel = new JLabel("Your Inventory");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        titleLabel.setBackground(new Color(250, 245, 235));
        titleLabel.setOpaque(true);
        add(titleLabel, BorderLayout.NORTH);
        
        // Scrollable items panel
        JScrollPane scrollPane = new JScrollPane(itemsPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollPane.getViewport().setBackground(new Color(255, 255, 255));
        scrollPane.setBackground(new Color(250, 245, 235));
        add(scrollPane, BorderLayout.CENTER);
        
        // Close button at bottom
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(250, 245, 235));
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.PLAIN, 14));
        closeButton.setBackground(new Color(139, 69, 19)); // Reddish-brown
        closeButton.setForeground(Color.WHITE);
        closeButton.setOpaque(true);
        closeButton.setBorderPainted(false);
        closeButton.setPreferredSize(new Dimension(120, 35));
        closeButton.addActionListener(e -> {
            setVisible(false);
            if (onCloseCallback != null) {
                onCloseCallback.run();
            }
        });
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Updates the inventory display with the current inventory.
     *
     * @param inventory the player's inventory
     */
    public void updateInventory(Inventory inventory) {
        this.currentInventory = inventory;
        itemsPanel.removeAll();
        
        if (inventory == null || inventory.getItems().isEmpty()) {
            JLabel emptyLabel = new JLabel("<html><div style='text-align: center; color: #666;'><br><br>Your inventory is empty.</div></html>");
            emptyLabel.setFont(new Font("Arial", Font.PLAIN, 16));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            itemsPanel.add(emptyLabel);
        } else {
            // Group items by name and count quantities
            Map<String, ItemInfo> itemMap = new HashMap<>();
            
            for (GameObject item : inventory.getItems()) {
                String itemName = item.getName();
                if (itemMap.containsKey(itemName)) {
                    itemMap.get(itemName).quantity++;
                } else {
                    itemMap.put(itemName, new ItemInfo(item, 1));
                }
            }
            
            // Create item cards
            for (ItemInfo itemInfo : itemMap.values()) {
                JPanel itemCard = createItemCard(itemInfo.item, itemInfo.quantity);
                itemCard.setAlignmentX(Component.LEFT_ALIGNMENT);
                itemsPanel.add(itemCard);
                itemsPanel.add(Box.createVerticalStrut(15));
            }
        }
        
        itemsPanel.revalidate();
        itemsPanel.repaint();
    }
    
    /**
     * Creates a visually appealing card for an inventory item.
     */
    private JPanel createItemCard(GameObject item, int quantity) {
        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBackground(new Color(250, 245, 235)); // Light beige
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 195, 185), 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        // Item name and quantity
        JPanel namePanel = new JPanel(new BorderLayout());
        namePanel.setBackground(card.getBackground());
        
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nameLabel.setForeground(Color.BLACK);
        namePanel.add(nameLabel, BorderLayout.WEST);
        
        if (quantity > 1) {
            JLabel quantityLabel = new JLabel("x" + quantity);
            quantityLabel.setFont(new Font("Arial", Font.BOLD, 16));
            quantityLabel.setForeground(new Color(100, 100, 100));
            namePanel.add(quantityLabel, BorderLayout.EAST);
        }
        
        card.add(namePanel, BorderLayout.NORTH);
        
        // Item description
        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            JTextArea descArea = new JTextArea(item.getDescription());
            descArea.setFont(new Font("Arial", Font.PLAIN, 13));
            descArea.setForeground(new Color(70, 70, 70));
            descArea.setBackground(card.getBackground());
            descArea.setEditable(false);
            descArea.setLineWrap(true);
            descArea.setWrapStyleWord(true);
            descArea.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
            card.add(descArea, BorderLayout.CENTER);
        }
        
        return card;
    }
    
    /**
     * Sets a callback to be executed when the window is closed.
     * @param callback the callback to execute
     */
    public void setOnCloseCallback(Runnable callback) {
        this.onCloseCallback = callback;
    }
    
    /**
     * Helper class to store item information with quantity.
     */
    private static class ItemInfo {
        GameObject item;
        int quantity;
        
        ItemInfo(GameObject item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }
    }
}

