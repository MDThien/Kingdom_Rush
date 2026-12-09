package ui;

import javax.swing.*;
import java.awt.*;

public abstract class MenuPanel extends JPanel {

    private final JPanel content;

    // Constructor
    public MenuPanel(String title) {

        setLayout(new GridBagLayout());
        setOpaque(false);

        content = new JPanel();

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBackground(new Color(40, 48, 35));

        content.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(210, 190, 140), 2
                ),
                BorderFactory.createEmptyBorder(
                    30, 40, 30, 40
                )
            )
        );

        // Menu title
        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
            new Font("Arial", Font.BOLD, 30)
        );

        titleLabel.setForeground(
            new Color(245, 225, 170)
        );

        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(titleLabel);

        content.add(Box.createVerticalStrut(30));

        add(content);
    }

    // Create menu button
    protected void addMenuButton(
            String text, Runnable action) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("Arial", Font.BOLD, 18)
        );

        button.setPreferredSize(
            new Dimension(220, 45)
        );

        button.setMaximumSize(
            new Dimension(220, 45)
        );

        button.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        button.setBackground(
            new Color(85, 105, 60)
        );

        button.setForeground(Color.WHITE);

        button.setFocusPainted(false);

        button.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        button.addActionListener(e -> action.run());

        content.add(button);

        content.add(Box.createVerticalStrut(12));
    }
}
