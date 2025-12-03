package view;

import domain.Inventory;
import domain.GameObject;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Consumer;

/**
 * File: InventoryWindow.java
 * Description: Displays a dedicated window showing the player's inventory with a better view of items.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
 * Eyad Nasser
 */
/**
 * InventoryWindow provides a dedicated GUI window for viewing inventory items in detail.
 */
public class InventoryWindow extends JFrame {

    private JPanel itemsPanel;
    private Inventory currentInventory;
    private Runnable onCloseCallback; // Callback when window closes
    private Consumer<GameObject> dropCallback; // Callback for dropping items
    private Consumer<GameObject> examineCallback; // Callback for examining items
    private Consumer<GameObject> useCallback; // Callback for using items
    private Consumer<GameObject> giveCallback;    // NEW Callback for giving items 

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
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (onCloseCallback != null) {
                    onCloseCallback.run();
                }
            }
            @Override
            public void windowDeactivated(WindowEvent e) {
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
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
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
        closeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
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
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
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
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        // Item name and quantity
        JPanel namePanel = new JPanel(new BorderLayout());
        namePanel.setBackground(card.getBackground());
        
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Color.BLACK);
        namePanel.add(nameLabel, BorderLayout.WEST);
        
        if (quantity > 1) {
            JLabel quantityLabel = new JLabel("x" + quantity);
            quantityLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            quantityLabel.setForeground(new Color(100, 100, 100));
            namePanel.add(quantityLabel, BorderLayout.EAST);
        }
        
        card.add(namePanel, BorderLayout.NORTH);
        
        // Action buttons: Examine, Use, Drop
        JButton examineButton = new JButton("Examine");
        examineButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        examineButton.setBackground(new Color(70, 130, 180)); // Steel blue
        examineButton.setForeground(Color.WHITE);
        examineButton.setOpaque(true);
        examineButton.setBorderPainted(false);
        examineButton.setPreferredSize(new Dimension(80, 30));
        examineButton.addActionListener(e -> {
            if (examineCallback != null) {
                examineCallback.accept(item);
            }
        });
        
        JButton useButton = new JButton("Use");
        useButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        useButton.setBackground(new Color(34, 139, 34)); // Forest green
        useButton.setForeground(Color.WHITE);
        useButton.setOpaque(true);
        useButton.setBorderPainted(false);
        useButton.setPreferredSize(new Dimension(80, 30));
        useButton.addActionListener(e -> {
            if (useCallback != null) {
                useCallback.accept(item);
            }
        });
        
        JButton dropButton = new JButton("Drop");
        dropButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dropButton.setBackground(new Color(139, 69, 19)); // Reddish-brown
        dropButton.setForeground(Color.WHITE);
        dropButton.setOpaque(true);
        dropButton.setBorderPainted(false);
        dropButton.setPreferredSize(new Dimension(80, 30));
        dropButton.addActionListener(e -> {
            if (dropCallback != null) {
                dropCallback.accept(item);
            }
        });

        JButton giveButton = new JButton("Give");   // NEW
        giveButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        giveButton.setBackground(new Color(255, 165, 0));        // orange-ish
        giveButton.setForeground(Color.WHITE);
        giveButton.setOpaque(true);
        giveButton.setBorderPainted(false);
        giveButton.setPreferredSize(new Dimension(80, 30));
        giveButton.addActionListener(e -> {
            if (giveCallback != null) {
                giveCallback.accept(item);
            }
        });


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setBackground(card.getBackground());
        buttonPanel.add(examineButton);
        buttonPanel.add(useButton);
        buttonPanel.add(dropButton);
        buttonPanel.add(giveButton);     // NEW
        card.add(buttonPanel, BorderLayout.SOUTH);
        
        return card;
    }
    
    /**
     * Sets a callback to be executed when an item is dropped.
     * @param callback the callback that receives the GameObject to drop
     */
    public void setDropCallback(Consumer<GameObject> callback) {
        this.dropCallback = callback;
    }
    
    /**
     * Sets a callback to be executed when an item is examined.
     * @param callback the callback that receives the GameObject to examine
     */
    public void setExamineCallback(Consumer<GameObject> callback) {
        this.examineCallback = callback;
    }
    
    /**
     * Sets a callback to be executed when an item is used.
     * @param callback the callback that receives the GameObject to use
     */
    public void setUseCallback(Consumer<GameObject> callback) {
        this.useCallback = callback;
    }

    /**
     * Sets a callback to be executed when an item is given.
     * @param callback the callback that receives the GameObject to give
     */
    public void setGiveCallback(Consumer<GameObject> callback) {    // NEW
        this.giveCallback = callback;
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

