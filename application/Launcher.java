package application;

import view.MainWindow;
import view.GameController;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import javax.swing.Timer;          // <-- use Swing Timer, not java.util.Timer
import java.io.File;

public class Launcher {

    public static void main(String[] args) {
        System.out.println(">>> LAUNCHER STARTED <<<");

        // Do heavy work in a background thread
        new Thread(() -> {
            try {
                // 1. Setup Data Path (still fine here)
                String jsonPath = "data/game.json";
                if (!new File(jsonPath).exists()) {
                    if (new File("game.json").exists()) jsonPath = "game.json";
                }

                System.out.println("1. Loading GameEngine (background thread)...");
                GameEngine engine = new GameEngine(jsonPath);

                // Once engine is ready, hop onto EDT for UI creation
                SwingUtilities.invokeLater(() -> {
                    try {
                        System.out.println("2. Creating MainWindow (EDT)...");
                        MainWindow window = new MainWindow("Adventure Game");

                        System.out.println("3. Creating GameController (EDT)...");
                        GameController controller = new GameController(engine, window);

                        System.out.println("4. Calling initializeGame() (EDT)...");
                        controller.initializeGame();

                        System.out.println("5. Setting Visible (EDT).");
                        window.setVisible(true);

                        // ---- EDT HEARTBEAT ----
                        // This timer runs on the Swing event-dispatch thread.
                        // If this keeps printing, the EDT is alive.
                        new Timer(5000, e ->
                                System.out.println("EDT heartbeat: " + System.currentTimeMillis())
                        ).start();
                        // ------------------------

                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(
                                null,
                                "Crash on Launch (UI): " + e.getMessage()
                        );
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                // Important: this is *not* on EDT, so use invokeLater for the dialog
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(
                                null,
                                "Crash on Launch (engine): " + e.getMessage()
                        )
                );
            }
        }, "GameInitThread").start();
    }
}
