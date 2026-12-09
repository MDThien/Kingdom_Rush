package ui;

public class PauseMenu extends MenuPanel {

    public PauseMenu(
            Runnable onResume,
            Runnable onRestart,
            Runnable onMainMenu) {

        super("GAME PAUSED");

        addMenuButton("Resume", onResume);

        addMenuButton("Restart", onRestart);

        addMenuButton("Main Menu", onMainMenu);
    }
}
