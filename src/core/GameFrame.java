package core;

import javax.swing.JFrame;

public class GameFrame extends JFrame {

    public GameFrame() {

        setTitle("Kingdom Defense");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(new GamePanel());

        pack();

        setLocationRelativeTo(null);

        setResizable(false);

        setVisible(true);
    }
}
