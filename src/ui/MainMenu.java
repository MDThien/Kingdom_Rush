package ui;

import javax.swing.JOptionPane;

public class MainMenu extends MenuPanel {

    public MainMenu(
            Runnable onPlay,
            Runnable onExit) {

        super("KINGDOM DEFENSE");

        // Play button
        addMenuButton("Play", onPlay);

        // Instructions button
        addMenuButton("Instructions", () -> {

            JOptionPane.showMessageDialog(
                this,
                "Click a BuildSpot to select a tower.\n"
                + "Press P to pause or resume.\n"
                + "Press R to restart.\n"
                + "Press W or Start Wave to start the next wave.\n"
                + "Click to build towers.\n"
                + "Complete all seven waves to win.",
                "Instructions",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        // Exit button
        addMenuButton("Exit", onExit);
    }
}
