package view;

import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;

/**
 * File: MenuView.java
 * Description: Manages the application menu bar.
 * @author Robin Hylands
 * 
 */

/**
 * TODO: add javadoc class comment
 * 
 */
public class MenuView extends JMenuBar {

    private JMenu gameMenu;
    private JMenuItem newGameItem;
    private JMenuItem quitItem;

    public MenuView() {
        initializeComponents();
        buildLayout();
    }

    private void initializeComponents() {
        gameMenu = new JMenu("Game");
        newGameItem = new JMenuItem("New Game");
        quitItem = new JMenuItem("Quit");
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