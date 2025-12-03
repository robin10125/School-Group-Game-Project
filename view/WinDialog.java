package view;

import javax.swing.*;
import java.awt.*;

/**
 * File: WinDialog.java
 * Description: Displays the win screen when a player wins the game.
 * Authors:
 * Hassan Dakhil
 */
/**
 * Displays the win screen when a player wins the game.
 */
public class WinDialog extends JDialog {
    
    private int userChoice = JOptionPane.CLOSED_OPTION;
    
    public WinDialog(JFrame parent) {
        super(parent, true);
        this.setUndecorated(true);
        this.setResizable(false);
        this.initializeComponents();
        this.pack();
        this.setLocationRelativeTo(parent);
    }
    
    private void initializeComponents() {
        this.setLayout(new BorderLayout());
        this.getContentPane().setBackground(Color.WHITE);
        
        final JPanel bannerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                final Graphics2D g2d = (Graphics2D) g.create();
                final GradientPaint gradient = new GradientPaint(0, 0,
                        new Color(210, 180, 140), 0, getHeight(), new Color(184, 134, 11));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        bannerPanel.setOpaque(false);
        bannerPanel.setPreferredSize(new Dimension(600, 60));
        bannerPanel.setLayout(new BorderLayout());
        
        final JLabel titleLabel = new JLabel("ADVENTURE GAME", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.BLACK);
        bannerPanel.add(titleLabel, BorderLayout.CENTER);
        
        this.add(bannerPanel, BorderLayout.NORTH);
        
        final JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        final JPanel winPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        winPanel.setBackground(Color.WHITE);
        winPanel.setOpaque(false);
        
        final JLabel popperLeft = new JLabel("🎉");
        popperLeft.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        
        final JLabel winLabel = new JLabel("You Win!");
        winLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        winLabel.setForeground(Color.BLACK);
        
        final JLabel popperRight = new JLabel("🎉");
        popperRight.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        
        winPanel.add(popperLeft);
        winPanel.add(winLabel);
        winPanel.add(popperRight);
        
        final JLabel congratsLabel = new JLabel("Congratulations on completing the Adventure Game!");
        congratsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        congratsLabel.setForeground(Color.BLACK);
        congratsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        congratsLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));
        
        final JPanel buttonPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(250, 245, 235));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2d.setColor(new Color(220, 210, 200));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2d.dispose();
            }
        };
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        buttonPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(300, Integer.MAX_VALUE));
        
        // Play Again button
        final JButton playAgainButton = createBeigeButton("Play Again");
        playAgainButton.addActionListener(_ -> {
            userChoice = JOptionPane.YES_OPTION;
            dispose();
        });

        // Exit Game button
        final JButton exitButton = createRedButton("Exit Game");
        exitButton.addActionListener(_ -> {
            userChoice = JOptionPane.NO_OPTION;
            dispose();
        });
        
        buttonPanel.add(playAgainButton);
        buttonPanel.add(Box.createVerticalStrut(15));
        buttonPanel.add(exitButton);

        contentPanel.add(winPanel);
        contentPanel.add(congratsLabel);
        contentPanel.add(buttonPanel);
        
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JButton createBeigeButton(String text) {
        final JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor = new Color(250, 245, 235); // Light beige
                if (getModel().isPressed()) {
                    bgColor = new Color(240, 235, 225);
                } else if (getModel().isRollover()) {
                    bgColor = new Color(255, 250, 240);
                }
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.setColor(new Color(220, 210, 200));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(Color.BLACK);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(250, 45));
        button.setMaximumSize(new Dimension(250, 45));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }
    
    private JButton createRedButton(String text) {
        final JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                final Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bgColor = new Color(139, 69, 19); // Reddish-brown
                if (getModel().isPressed()) {
                    bgColor = new Color(120, 50, 10);
                } else if (getModel().isRollover()) {
                    bgColor = new Color(160, 80, 30);
                }
                
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.setColor(new Color(100, 40, 10));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2d.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setPreferredSize(new Dimension(250, 45));
        button.setMaximumSize(new Dimension(250, 45));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        return button;
    }
    
    public int showDialog() {
        setVisible(true);
        return userChoice;
    }
}

