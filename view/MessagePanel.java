package view;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * File: MessagePanel.java
 * Description: Displays narrative text, command results, and general feedback to the player.
 * Authors: 
 * Robin Hylands 
 * Alex Nguyen
 * Hassan Dakhil
 */
/** 
 * The MessagePanel acts as the main text output area. Messages are appended or replaced depending on how the controller uses it.
 */
public class MessagePanel extends JPanel {

    private JTextArea textArea; // Keep for compatibility
    private JLabel logLabel; // Will display bulleted list as HTML
    private java.util.List<String> messageHistory;

    /**
     * Constructs a new MessagePanel and initializes the text area.
     */
    public MessagePanel() {
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes the underlying components with beige styling.
     */
    private void initializeComponents() {
        setBackground(new Color(250, 245, 235)); // Light beige
        messageHistory = new java.util.ArrayList<>();
        
        logLabel = new JLabel();
        logLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        logLabel.setForeground(Color.BLACK);
        logLabel.setVerticalAlignment(JLabel.TOP);
        
        // Keep textArea for compatibility but hide it
        textArea = new JTextArea(6, 60);
        textArea.setVisible(false);
    }

    /**
     * Sets up the layout and adds bulleted list display.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(250, 245, 235)); // Light beige
        
        JLabel logTitle = new JLabel("Output Log");
        logTitle.setFont(new Font("Arial", Font.BOLD, 14));
        logTitle.setForeground(Color.BLACK);
        logTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(logTitle, BorderLayout.NORTH);
        
        // White panel for log list
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBackground(new Color(255, 255, 255));
        logPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 195, 185), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        logPanel.add(logLabel, BorderLayout.NORTH);
        add(logPanel, BorderLayout.CENTER);
    }
    
    /**
     * Updates the bulleted list display from message history.
     */
    private void updateLogDisplay() {
        if (messageHistory.isEmpty()) {
            logLabel.setText("<html></html>");
        } else {
            StringBuilder html = new StringBuilder("<html>");
            for (String msg : messageHistory) {
                html.append("• ").append(escapeHtml(msg)).append("<br>");
            }
            html.append("</html>");
            logLabel.setText(html.toString());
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
     * Replaces the current contents with a new message.
     *
     * @param message the message to display
     */
    public void showMessage(String message) {
        messageHistory.clear();
        if (message != null && !message.isEmpty()) {
            messageHistory.add(message);
        }
        updateLogDisplay();
        if (textArea != null) {
            textArea.setText(message == null ? "" : message);
            textArea.setCaretPosition(0);
        }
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
        messageHistory.add(message);
        // Keep last 20 messages
        if (messageHistory.size() > 20) {
            messageHistory.remove(0);
        }
        updateLogDisplay();
        if (textArea != null) {
            textArea.append("\n" + message);
        }
    }

    /**
     * Clears all messages from the panel.
     */
    public void clear() {
        messageHistory.clear();
        updateLogDisplay();
        if (textArea != null) {
            textArea.setText("");
        }
    }
}
