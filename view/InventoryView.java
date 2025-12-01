package view;

import domain.Inventory;
import domain.GameObject;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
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

    /**
     * Constructs a new InventoryView and initializes UI components.
     */
    public InventoryView() {
        initializeComponents();
        buildLayout();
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
