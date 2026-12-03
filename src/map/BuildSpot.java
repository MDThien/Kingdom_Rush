package map;

import java.awt.*;

public class BuildSpot {

    // Attributes
    private final int x;
    private final int y;
    private final int radius = 22;

    // Constructor
    public BuildSpot(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Getters
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    // Check mouse position
    public boolean contains(int mouseX, int mouseY) {

        int dx = mouseX - x;
        int dy = mouseY - y;

        return dx * dx + dy * dy <= radius * radius;
    }

    // Draw BuildSpot
    public void draw(Graphics2D g2, boolean selected) {

        g2.setColor(new Color(165, 145, 100));

        g2.fillOval(
            x - radius,
            y - radius,
            radius * 2,
            radius * 2
        );

        if (selected) {
            g2.setColor(Color.YELLOW);
        } else {
            g2.setColor(new Color(230, 210, 160));
        }

        g2.setStroke(new BasicStroke(3));

        g2.drawOval(
            x - radius,
            y - radius,
            radius * 2,
            radius * 2
        );

        // Draw plus symbol
        g2.drawLine(x - 7, y, x + 7, y);
        g2.drawLine(x, y - 7, x, y + 7);
    }
}
