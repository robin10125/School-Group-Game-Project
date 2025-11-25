package adventure.ui;

import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;

/**
 * File: MessagePanel.java
 * Description:
 *     Displays narrative text, command results, and general feedback
 *     to the player.
 * Authors: 
 * Robin Hylands 
 * 
 * 
 * The MessagePanel acts as the main text output area. Messages
 * are appended or replaced depending on how the controller uses it.
 */
public class MessagePanel extends JPanel {

    private JTextArea textArea;

    /**
     * Constructs a new MessagePanel and initializes the text area.
     */
    public MessagePanel() {
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes the underlying text area.
     */
    private void initializeComponents() {
        textArea = new JTextArea(6, 60);
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
    }

    /**
     * Sets up the layout and adds scrollable text area.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        add(new JScrollPane(textArea), BorderLayout.CENTER);
    }

    /**
     * Replaces the current contents with a new message.
     *
     * @param message the message to display
     */
    public void showMessage(String message) {
        textArea.setText(message == null ? "" : message);
        textArea.setCaretPosition(0);
    }

    /**
     * Appends a new message to the existing contents.
     *
     * @param message the message to append
     */
    public void appendMessage(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        textArea.append("\n" + message);
    }

    /**
     * Clears all messages from the panel.
     */
    public void clear() {
        textArea.setText("");
    }
}
