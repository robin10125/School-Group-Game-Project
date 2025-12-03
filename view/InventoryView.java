package view;

import domain.Inventory;
import domain.GameObject;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * File: InventoryView.java
 * Description: Displays the contents of the player's inventory in a list form.
 * Authors: 
 * Robin Hylands 
 * Hassan Dakhil
 * Eyad Nasser
 */
/**
 * Displays the contents of the player's inventory.
 */
public class InventoryView extends JPanel {

    private JLabel titleLabel;
    private JLabel itemsLabel; // Will display bulleted list as HTML
    private JList<String> itemList; // Keep for controller compatibility
    
    // Beige color scheme to match reference
    private final Color PANEL_BG = new Color(250, 245, 235); // Light beige
    private final Color LIST_BG = new Color(255, 255, 255); // White for list
    private final Color BORDER_COLOR = new Color(200, 195, 185); // Beige border

    /**
     * Constructs a new InventoryView and initializes UI components.
     */
    public InventoryView() {
        initializeComponents();
        buildLayout();
        // No longer need hover effects for bulleted list
    }

    /**
     * Initializes labels and list controls used for inventory display.
     */
    private void initializeComponents() {
        setBackground(PANEL_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        titleLabel = new JLabel("📦 Items in Location:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(new Color(40, 40, 40));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        
        // Use JList for clickable functionality
        itemList = new JList<>();
        itemList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        itemList.setBackground(LIST_BG);
        itemList.setSelectionBackground(new Color(255, 165, 0, 100));
        itemList.setSelectionForeground(new Color(30, 30, 30));
        itemList.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        // Custom renderer to show bullet points - but value already has bullet from displayNames
        itemList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                // Value already includes bullet point from displayNames, just use it as-is
                if (value != null) {
                    ((JLabel) c).setText(value.toString());
                }
                
                if (isSelected) {
                    c.setBackground(new Color(200, 200, 200));
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(LIST_BG);
                    c.setForeground(Color.BLACK);
                }
                
                // Add padding
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
                
                return c;
            }
        });
        
        // Keep itemsLabel for compatibility but don't use it
        itemsLabel = new JLabel();
        itemsLabel.setVisible(false);
    }

    /**
     * Arranges controls inside the panel.
     */
    private void buildLayout() {
        setLayout(new BorderLayout(0, 10));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(PANEL_BG);
        titlePanel.add(titleLabel, BorderLayout.WEST);
        add(titlePanel, BorderLayout.NORTH);
        
        // White panel for items list
        JPanel itemsPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                g2d.setColor(LIST_BG);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 8, 8);
                g2d.setColor(new Color(226, 232, 240));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 8, 8);
                g2d.dispose();
            }
        };
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        // Use scroll pane with JList for clickable items
        JScrollPane scrollPane = new JScrollPane(itemList);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(LIST_BG);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        itemsPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(itemsPanel, BorderLayout.CENTER);
    }
    /**
     * Updates the display to show the items in the provided inventory as a bulleted list.
     * NOTE: This is kept for backward compatibility but updateLocationObjects should be used instead.
     *
     * @param inventory the player's inventory
     */
    public void updateInventory(Inventory inventory) {
        // This method is kept for backward compatibility but should not be used
        // Use updateLocationObjects instead
        updateLocationObjects(null);
    }
    
    /**
     * Updates the display to show ALL objects and characters in the current location.
     *
     * @param location the current location
     */
    public void updateLocationObjects(domain.Location location) {
        if (location == null) {
            itemsLabel.setText("<html><div style='padding: 5px;'></div></html>");
            itemList.setListData(new String[0]);
            return;
        }
        
        // Get ALL objects from location (both pickable and fixed)
        List<GameObject> locationObjects = location.getObjects();
        // Get all characters/NPCs
        List<domain.Character> characters = location.getCharacters();
        
        Map<String, Integer> itemCounts = new HashMap<>();
        List<String> itemNames = new ArrayList<>();
        
        // Add all objects (pickable and fixed) - show ALL objects, not just pickable
        for (GameObject obj : locationObjects) {
            String itemName = obj.getName();
            // Get quantity from location's internal map
            int count = getLocationObjectQuantity(location, obj);
            if (count > 0) {
                itemCounts.put(itemName, itemCounts.getOrDefault(itemName, 0) + count);
                if (!itemNames.contains(itemName)) {
                    itemNames.add(itemName);
                }
            }
        }
        
        // Add all characters/NPCs
        for (domain.Character character : characters) {
            String charName = "[NPC] " + character.getName();
            itemCounts.put(charName, 1);
            itemNames.add(charName);
        }
        
        // Build list data with quantities and NPC prefix
        if (itemCounts.isEmpty()) {
            itemList.setListData(new String[0]);
        } else {
            String[] displayNames = new String[itemNames.size()];
            String[] listData = new String[itemNames.size()]; // For controller to find objects
            boolean[] isCharacter = new boolean[itemNames.size()]; // Track if item is an NPC
            int index = 0;
            for (String itemName : itemNames) {
                int count = itemCounts.get(itemName);
                boolean isNPC = itemName.startsWith("[NPC] ");
                String baseName = itemName.replace("[NPC] ", "");
                
                // Display name with quantity and NPC prefix
                if (count > 1 && !isNPC) {
                    displayNames[index] = count + "x " + itemName;
                } else {
                    displayNames[index] = itemName;
                }
                
                // List data stores base name for controller lookups
                listData[index] = baseName;
                isCharacter[index] = isNPC;
                index++;
            }
            
            // Set model with display names
            DefaultListModel<String> model = new DefaultListModel<>();
            for (String displayName : displayNames) {
                model.addElement(displayName);
            }
            itemList.setModel(model);
            
            // Store mapping for getting actual object names and type
            itemList.putClientProperty("itemNames", listData);
            itemList.putClientProperty("isCharacter", isCharacter);
            
            // Debug output
            System.out.println("Items panel updated with " + itemNames.size() + " items");
        }
        
        // Force repaint and revalidate
        itemList.revalidate();
        itemList.repaint();
        this.revalidate();
        this.repaint();
    }
    
    /**
     * Helper method to get quantity of an object in a location.
     */
    private int getLocationObjectQuantity(domain.Location location, GameObject obj) {
        // Access the internal objects map using reflection
        try {
            java.lang.reflect.Field objectsField = domain.Location.class.getDeclaredField("objects");
            objectsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<GameObject, Integer> objectsMap = (Map<GameObject, Integer>) objectsField.get(location);
            return objectsMap.getOrDefault(obj, 1);
        } catch (Exception e) {
            // Fallback: assume quantity 1 if object exists
            return 1;
        }
    }
    
    /**
     * Escapes HTML special characters.
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }

    /**
     * Returns the currently selected item name, or null if no selection exists
     * This extracts the actual object name from the display string (removes quantity and NPC prefix)
     *
     * @return the selected item name, or null
     */
    public String getSelectedItemName() {
        int selectedIndex = itemList.getSelectedIndex();
        if (selectedIndex < 0) {
            return null;
        }
        
        // Get the actual item names from client property
        String[] itemNames = (String[]) itemList.getClientProperty("itemNames");
        if (itemNames != null && selectedIndex < itemNames.length) {
            return itemNames[selectedIndex];
        }
        
        // Fallback: parse from display string
        String selected = itemList.getSelectedValue();
        if (selected == null) return null;
        
        // Remove "• " prefix if present (from renderer)
        selected = selected.replaceFirst("^•\\s*", "");
        // Remove quantity prefix (e.g., "3x ")
        selected = selected.replaceFirst("^\\d+x\\s+", "");
        // Remove NPC prefix
        selected = selected.replaceFirst("^\\[NPC\\]\\s+", "");
        
        return selected;
    }
    
    /**
     * Returns the JList component, used by Controller to attach mouse listeners
     * @return the JList of items
     */
    public JList<String> getItemList() {
        return itemList;
    }
}

