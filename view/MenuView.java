package view;

import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import java.awt.Font;
import java.awt.Color;

/**
 * File: MenuView.java
 * Description:
 * Manages the application menu bar.
 * Authors:
 * Robin Hylands
 * Alex Nguyen
 * Hassan Dakhil
 */
/**
 * The MenuView class defines the top-left menu bar for the game. It provides core application menu options
 * such as starting a new game and exiting the application.
 * 
 */
public class MenuView extends JMenuBar {

    private JMenu gameMenu;
    private JMenuItem newGameItem;
    private JMenuItem quitItem;

    public MenuView() {
        setBackground(new Color(245, 247, 250));
        initializeComponents();
        buildLayout();
    }

    private void initializeComponents() {
        Font menuFont = new Font("Segoe UI", Font.PLAIN, 12);
        
        gameMenu = new JMenu("Game");
        gameMenu.setFont(menuFont);
        gameMenu.setForeground(new Color(30, 41, 59));
        
        newGameItem = new JMenuItem("New Game");
        newGameItem.setFont(menuFont);
        newGameItem.setForeground(new Color(30, 41, 59));
        
        quitItem = new JMenuItem("Quit");
        quitItem.setFont(menuFont);
        quitItem.setForeground(new Color(30, 41, 59));
    }

    private void buildLayout() {
        gameMenu.add(newGameItem);
        gameMenu.addSeparator();
        gameMenu.add(quitItem);
        
        this.add(gameMenu);
    }

    public JMenuItem getNewGameItem() {
        return newGameItem;
    }

    public JMenuItem getQuitItem() {
        return quitItem;
    }
}