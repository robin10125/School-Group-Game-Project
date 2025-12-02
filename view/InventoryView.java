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
import java.util.List;


/**
 * File: InventoryView.java
 * Description: Displays the contents of the player's inventory in a list form.
 * Authors: 
 * Robin Hylands 
 * 
 */
/**
 * Displays the contents of the player's inventory.
 */
public class InventoryView extends JPanel {

    private JLabel titleLabel;
    private JList<String> itemList;
    
    private int hoveredIndex = -1;

    /**
     * Constructs a new InventoryView and initializes UI components.
     */
    public InventoryView() {
        initializeComponents();
        buildLayout();
        setupHoverEffect();
    }

    /**
     * Initializes labels and list controls used for inventory display.
     */
    private void initializeComponents() {
        titleLabel = new JLabel("Inventory");
        itemList = new JList<>();
    }

    /**
     * Arranges controls inside the panel.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        add(titleLabel, BorderLayout.NORTH);
        add(new JScrollPane(itemList), BorderLayout.CENTER);
    }
    
    /**
     * Configures the JList to track mouse movement and render the hover color.
     */
    private void setupHoverEffect() {
        //Add Mouse Motion Listener to track where the mouse is
        itemList.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int index = itemList.locationToIndex(e.getPoint());
                
                // Only trigger repaint if the index actually changed
                if (index != hoveredIndex) {
                    hoveredIndex = index;
                    itemList.repaint();
                }
            }
        });

        //Add Mouse Listener to reset when mouse leaves the list
        itemList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredIndex = -1;
                itemList.repaint();
            }
        });

        //Custom Renderer to change background color based on hoveredIndex
        itemList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                // Let the default renderer do the hard work (text, font, etc)
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                // Apply custom colors
                if (isSelected) {
                    c.setBackground(Color.YELLOW);
                    c.setForeground(Color.BLACK);
                } else if (index == hoveredIndex) {
                    c.setBackground(new Color(230, 240, 255)); // Light Blue Hover
                    c.setForeground(Color.BLACK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                
                return c;
            }
        });
    }
    /**
     * Updates the JList to show the items in the provided inventory.
     *
     * @param inventory the player's inventory
     */
    public void updateInventory(Inventory inventory) {
        List<GameObject> items = inventory.getItems();
        String[] names = items.stream()
                .map(GameObject::getName)
                .toArray(String[]::new);
        itemList.setListData(names);
    }

    /**
     * Returns the currently selected item name, or null if no selection exists
     *
     * @return the selected item name, or null
     */
    public String getSelectedItemName() {
        return itemList.getSelectedValue();
    }
    
    /**
     * Returns the JList component, used by Controller to attach mouse listeners
     * @return the JList of items
     */
    public JList<String> getItemList() {
        return itemList;
    }
}
