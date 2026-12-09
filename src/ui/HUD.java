package ui;

import java.awt.*;
import model.Player;
import core.GameState;

public class HUD {

    public void draw(
            Graphics2D g2,
            Player player,
            GameState state,
            int currentWave,
            int totalWaves) {

        // Create separate graphics context
        Graphics2D g = (Graphics2D) g2.create();

        // HUD background
        g.setColor(new Color(30, 35, 30, 230));
        g.fillRoundRect(15, 15, 255, 83, 15, 15);

        // HUD border
        g.setColor(new Color(210, 190, 145));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(15, 15, 255, 83, 15, 15);

        g.setFont(new Font("Arial", Font.BOLD, 18));

        // Lives
        g.setColor(new Color(255, 120, 120));

        g.drawString(
            "Lives: " + player.getLives(),
            30, 42
        );

        // Gold
        g.setColor(new Color(255, 215, 80));

        g.drawString(
            "Gold: " + player.getGold(),
            145, 42
        );

        // Separator
        g.setColor(new Color(160, 150, 120));
        g.drawLine(28, 55, 257, 55);

        // Wave information
        g.setColor(Color.WHITE);

        String waveText =
            "WAVE " + currentWave + "/" + totalWaves;

        FontMetrics fm = g.getFontMetrics();

        int waveX =
            15 + (255 - fm.stringWidth(waveText)) / 2;

        g.drawString(waveText, waveX, 81);

        // Keyboard controls
        g.setColor(new Color(30, 35, 30, 230));
        g.fillRoundRect(670, 15, 215, 48, 10, 10);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));

        String pauseText =
            state == GameState.PAUSED
            ? "P: Resume"
            : "P: Pause";

        g.drawString(pauseText, 685, 44);
        g.drawString("R: Restart", 785, 44);

        g.dispose();
    }
}
