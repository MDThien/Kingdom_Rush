package core;

import javax.swing.JPanel;
import java.awt.*;
import map.GameMap;

public class GamePanel extends JPanel {

    private final GameMap gameMap;

    public GamePanel() {

        setPreferredSize(new Dimension(900, 600));

        gameMap = new GameMap();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        gameMap.draw(g2);

        g2.dispose();
    }
}
