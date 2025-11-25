package adventure.ui;

import adventure.model.Location;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

/**
 * File: LocationView.java
 * Description:
 *     Displays the current location, including its name and description,
 *     and optionally an image in the future.
 * Authors: 
 * Robin Hylands 
 * 
 * 
 * The LocationView is a simple Swing panel that updates whenever the
 * player moves to a new location in the world.
 */
public class LocationView extends JPanel {

    private JLabel nameLabel;
    private JTextArea descriptionArea;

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
        descriptionArea = new JTextArea(8, 30);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
    }

    /**
     * Sets up the panel layout and adds components.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        add(nameLabel, BorderLayout.NORTH);
        add(new JScrollPane(descriptionArea), BorderLayout.CENTER);
    }

    /**
     * Updates the panel to display the given location's information.
     *
     * @param location the current location in the game world
     */
    public void updateLocation(Location location) {
        if (location == null) {
            nameLabel.setText("Unknown location");
            descriptionArea.setText("");
        } else {
            nameLabel.setText(location.getName());
            descriptionArea.setText(location.getDescription());
        }
    }
}
