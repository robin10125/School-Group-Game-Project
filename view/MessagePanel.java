package view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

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
        messageHistory = new ArrayList<>();
        
        logLabel = new JLabel();
        logLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        logLabel.setForeground(new Color(60, 60, 60));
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
        
        JLabel logTitle = new JLabel("📋 Output Log");
        logTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logTitle.setForeground(new Color(40, 40, 40));
        logTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        add(logTitle, BorderLayout.NORTH);
        
        // White panel for log list
        JPanel logPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(0, 0, 0, 10));
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 8, 8);
                g2d.setColor(new Color(226, 232, 240));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 8, 8);
                g2d.dispose();
            }
        };
        logPanel.setOpaque(false);
        logPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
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
