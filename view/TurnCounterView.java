package adventure.ui;

import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.BorderLayout;

/**
 * File: TurnCounterView.java
 * Description:
 *     Displays the number of turns taken and the total turn limit, if any.
 * Authors: 
 * Robin Hylands 
 *
 * 
 * 
 * 
 * The TurnCounterView is a small status panel that the controller updates
 * after each command execution.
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
     * Initializes the status label.
     */
    private void initializeComponents() {
        label = new JLabel("Turns: 0 / 0");
    }

    /**
     * Places the label within the panel.
     */
    private void buildLayout() {
        setLayout(new BorderLayout());
        add(label, BorderLayout.NORTH);
    }

    /**
     * Updates the label to show the current turn count and the limit.
     *
     * @param turnsTaken number of turns used so far
     * @param turnLimit maximum allowed turns
     */
    public void updateTurns(int turnsTaken, int turnLimit) {
        label.setText("Turns: " + turnsTaken + " / " + turnLimit);
    }
}
