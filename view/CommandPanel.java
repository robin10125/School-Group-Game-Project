package adventure.ui;

import javax.swing.JPanel;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.JLabel;
import javax.swing.BoxLayout;
import java.awt.event.ActionListener;

/**
 * File: CommandPanel.java
 * Description:
 *     Provides controls for the player to issue commands to the game,
 *     such as entering text or clicking buttons.
 * Authors: 
 * Robin Hylands 
 * 
 * 
 * This panel is intentionally simple and can be wired to the GameController
 * to execute actions like "go", "use", "take", and "give".
 */
public class CommandPanel extends JPanel {

    private JLabel promptLabel;
    private JTextField commandField;
    private JButton executeButton;

    /**
     * Constructs a new CommandPanel and initializes UI controls.
     */
    public CommandPanel() {
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes labels, text field, and buttons used for command entry.
     */
    private void initializeComponents() {
        promptLabel = new JLabel("Command:");
        commandField = new JTextField(30);
        executeButton = new JButton("Go");
    }

    /**
     * Sets up the panel layout and adds controls in a horizontal line.
     */
    private void buildLayout() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        add(promptLabel);
        add(commandField);
        add(executeButton);
    }

    /**
     * Attaches an ActionListener that will be triggered when the user
     * clicks the execute button or presses Enter in the text field.
     *
     * @param listener the action listener provided by the controller
     */
    public void setCommandListener(ActionListener listener) {
        executeButton.addActionListener(listener);
        commandField.addActionListener(listener);
    }

    /**
     * Returns the raw text entered by the player.
     *
     * @return command string from the text field
     */
    public String getCommandText() {
        return commandField.getText();
    }

    /**
     * Clears the text field after a command is processed.
     */
    public void clearCommandText() {
        commandField.setText("");
    }

    /**
     * Enables or disables user input controls.
     *
     * @param enabled true to enable input, false to disable
     */
    public void setInputEnabled(boolean enabled) {
        commandField.setEnabled(enabled);
        executeButton.setEnabled(enabled);
    }
}
