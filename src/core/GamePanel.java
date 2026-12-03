package core;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import map.GameMap;
import map.BuildSpot;

public class GamePanel extends JPanel {

    private final GameMap gameMap;

    private BuildSpot selectedSpot;

    public GamePanel() {

        setPreferredSize(new Dimension(900, 600));

        gameMap = new GameMap();

        selectedSpot = null;

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                if (SwingUtilities.isLeftMouseButton(e)) {

                    selectedSpot = gameMap.findBuildSpot(
                        e.getX(),
                        e.getY()
                    );

                    repaint();
                }
            }
        });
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

        gameMap.drawBuildSpots(g2, selectedSpot);

        g2.dispose();
    }
}
