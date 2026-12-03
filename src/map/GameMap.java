package map;

import java.awt.*;
import java.awt.geom.Path2D;

public class GameMap {

    private final Point[] waypoints = {

        new Point(470, 60),
        new Point(470, 170),
        new Point(420, 225),
        new Point(300, 255),
        new Point(235, 305),
        new Point(225, 385),
        new Point(280, 445),
        new Point(415, 445),
        new Point(505, 415),
        new Point(610, 450),
        new Point(705, 420),
        new Point(765, 350),
        new Point(900, 350)
    };

    private final BuildSpot[] buildSpots = {

    new BuildSpot(390, 110),
    new BuildSpot(340, 165),
    new BuildSpot(330, 325),
    new BuildSpot(145, 350),
    new BuildSpot(350, 520),
    new BuildSpot(500, 335),
    new BuildSpot(620, 525),
    new BuildSpot(790, 435)
};

    public Point[] getWaypoints() {

        Point[] copy = new Point[waypoints.length];

        for (int i = 0; i < waypoints.length; i++) {
            copy[i] = new Point(waypoints[i]);
        }

        return copy;
    }

    public void draw(Graphics2D g2) {

        // Draw grass
        g2.setColor(new Color(110, 155, 65));
        g2.fillRect(0, 0, 900, 600);

        // Create the path
        Path2D path = new Path2D.Double();

        path.moveTo(
            waypoints[0].x,
            waypoints[0].y
        );

        for (int i = 1; i < waypoints.length; i++) {

            path.lineTo(
                waypoints[i].x,
                waypoints[i].y
            );
        }

        // Draw road border
        g2.setColor(new Color(155, 120, 65));

        g2.setStroke(new BasicStroke(
            70,
            BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND
        ));

        g2.draw(path);

        // Draw road surface
        g2.setColor(new Color(220, 190, 125));

        g2.setStroke(new BasicStroke(
            60,
            BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND
        ));

        g2.draw(path);
    }
    
    public void drawBuildSpots(
        Graphics2D g2, BuildSpot selectedSpot) {

    for (BuildSpot spot : buildSpots) {

        spot.draw(g2, spot == selectedSpot);
    }
        
        public BuildSpot findBuildSpot(int mouseX, int mouseY) {

    for (BuildSpot spot : buildSpots) {

        if (spot.contains(mouseX, mouseY)) {
            return spot;
        }
    }

    return null;
}
}
