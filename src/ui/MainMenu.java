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
                + "Press R to restart.\n\n"
                + "Tower and Wave systems are "
                + "not integrated yet.",
                "Instructions",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        // Exit button
        addMenuButton("Exit", onExit);
    }
}
