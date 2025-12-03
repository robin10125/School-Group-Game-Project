package view;

import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.BorderFactory;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * File: TurnCounterView.java
 * Description: Displays the number of turns taken and the total turn limit, if any.
 * Authors: 
 * Robin Hylands
 * Hassan Dakhil
 *
 */
/** 
 * The TurnCounterView is a small status panel that the controller updates after each command execution.
 */
public class TurnCounterView extends JPanel {

    private JLabel label;

    /**
     * Constructs a new TurnCounterView and initializes its label.
     */
    public TurnCounterView() {
        initializeComponents();
        buildLayout();
    }

    /**
     * Initializes the status label with modern styling.
     */
    private void initializeComponents() {
        setBackground(new Color(245, 247, 250));
        
        label = new JLabel("Turns: 0 / 0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(30, 41, 59)); // Dark slate
        label.setHorizontalAlignment(JLabel.CENTER);
        label.setVerticalAlignment(JLabel.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * Places the label within the panel.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 250));
        add(label, BorderLayout.CENTER);
    }

    /**
     * Updates the label to show the current turn count and the limit.
     *
     * @param turnsTaken number of turns used so far
     * @param turnLimit maximum allowed turns
     */
    public void updateTurns(int turnsTaken, int turnLimit) {
        label.setText("<html><div style='text-align: center;'>" +
                     "<div style='font-size: 12px; color: #64748b; margin-bottom: 4px;'>TURNS</div>" +
                     "<div style='font-size: 16px; font-weight: bold; color: #1e293b;'>" + 
                     turnsTaken + " / " + turnLimit + "</div></div></html>");
    }
}
