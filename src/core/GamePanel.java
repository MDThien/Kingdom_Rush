package core;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import map.BuildSpot;
import ui.HUD;
import ui.MainMenu;
import ui.PauseMenu;

public class GamePanel extends JPanel {

    // Attributes
    private final GameManager gameManager;
    private final HUD hud;

    private BuildSpot selectedSpot;
    private JPopupMenu towerMenu;

    private final Timer timer;
    private long lastTime;

    // Menu system
    private final CardLayout menuLayout;
    private final JPanel menuLayer;

    // =============================
    // CONSTRUCTOR
    // =============================

    public GamePanel() {

        setPreferredSize(new Dimension(900, 600));

        setLayout(new BorderLayout());

        gameManager = new GameManager();
        hud = new HUD();

        selectedSpot = null;

        // Initialize menu layer
        menuLayout = new CardLayout();

        menuLayer = new JPanel(menuLayout);
        menuLayer.setOpaque(false);

        setupMenus();
        setupMouseListener();
        setupKeyBindings();

        timer = new Timer(16, e -> updateGame());

        refreshMenu();
    }

    // =============================
    // MENU SYSTEM
    // =============================

    private void setupMenus() {

        MainMenu mainMenu = new MainMenu(

            // Play
            () -> changeState(gameManager::startGame),

            // Exit
            this::exitGame
        );

        PauseMenu pauseMenu = new PauseMenu(

            // Resume
            () -> changeState(gameManager::resumeGame),

            // Restart
            () -> changeState(gameManager::restartGame),

            // Return to main menu
            () -> changeState(gameManager::returnToMenu)
        );

        menuLayer.add(mainMenu, "MENU");

        menuLayer.add(pauseMenu, "PAUSED");

        add(menuLayer, BorderLayout.CENTER);
    }

    private void refreshMenu() {

        closeTowerMenu();

        selectedSpot = null;

        GameState state = gameManager.getState();

        if (state == GameState.MENU) {

            menuLayout.show(menuLayer, "MENU");

            menuLayer.setVisible(true);

        } else if (state == GameState.PAUSED) {

            menuLayout.show(menuLayer, "PAUSED");

            menuLayer.setVisible(true);

        } else {

            menuLayer.setVisible(false);
        }

        revalidate();
        repaint();
    }

    private void changeState(Runnable action) {

        action.run();

        lastTime = System.nanoTime();

        refreshMenu();
    }

    private void exitGame() {

        Window window =
            SwingUtilities.getWindowAncestor(this);

        if (window != null) {

            window.dispatchEvent(
                new WindowEvent(
                    window,
                    WindowEvent.WINDOW_CLOSING
                )
            );
        }
    }

    // =============================
    // TIMER LIFECYCLE
    // =============================

    @Override
    public void addNotify() {

        super.addNotify();

        lastTime = System.nanoTime();

        timer.start();
    }

    @Override
    public void removeNotify() {

        timer.stop();

        super.removeNotify();
    }

    // =============================
    // GAME LOOP
    // =============================

    private void updateGame() {

        long currentTime = System.nanoTime();

        double deltaTime =
            (currentTime - lastTime)
            / 1_000_000_000.0;

        lastTime = currentTime;

        deltaTime = Math.min(deltaTime, 0.05);

        GameState previousState =
            gameManager.getState();

        gameManager.update(deltaTime);

        if (previousState != gameManager.getState()) {

            refreshMenu();
        }

        repaint();
    }

    // =============================
    // MOUSE EVENTS
    // =============================

    private void setupMouseListener() {

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {

                if (gameManager.getState()
                        != GameState.PLAYING) {
                    return;
                }

                if (SwingUtilities.isLeftMouseButton(e)) {

                    selectedSpot = gameManager
                            .getGameMap()
                            .findBuildSpot(
                                e.getX(),
                                e.getY()
                            );

                    repaint();

                    if (selectedSpot != null) {

                        showTowerMenu(
                            e.getX(),
                            e.getY()
                        );

                    } else {

                        closeTowerMenu();
                    }
                }
            }
        });
    }

    // =============================
    // KEYBOARD CONTROLS
    // =============================

    private void setupKeyBindings() {

        InputMap inputMap = getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actionMap = getActionMap();

        // P - Pause / Resume
        inputMap.put(
            KeyStroke.getKeyStroke("pressed P"),
            "pause"
        );

        actionMap.put("pause", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (gameManager.getState()
                        == GameState.PLAYING) {

                    changeState(gameManager::pauseGame);

                } else if (gameManager.getState()
                        == GameState.PAUSED) {

                    changeState(gameManager::resumeGame);
                }
            }
        });

        // R - Restart
        inputMap.put(
            KeyStroke.getKeyStroke("pressed R"),
            "restart"
        );

        // W - Start next wave

        inputMap.put(
            KeyStroke.getKeyStroke("pressed W"),
            "startWave"
        );

        actionMap.put("startWave", new AbstractAction() {

    @Override
    public void actionPerformed(ActionEvent e) {

        boolean started =
            gameManager.startNextWave();

        if (started) {

            System.out.println("Wave started!");

        } else {

            System.out.println("Cannot start wave.");
        }

        repaint();
    }
    });

        actionMap.put("restart", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (gameManager.getState()
                        != GameState.MENU) {

                    changeState(
                        gameManager::restartGame
                    );
                }
            }
        });
    }

    // =============================
    // RENDERING
    // =============================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // 1. Map
        gameManager.getGameMap().draw(g2);

        // 2. BuildSpots
        gameManager.getGameMap()
                   .drawBuildSpots(g2, selectedSpot);

        gameManager.drawSystems(g2);

        // 5. HUD
        if (gameManager.getState()
                != GameState.MENU) {

            hud.draw(
                g2,
                gameManager.getPlayer(),
                gameManager.getState(),
                gameManager.getCurrentWave(),
                gameManager.getTotalWaves()
            );
        }

        // 6. State overlays
        GameState state = gameManager.getState();

        if (state == GameState.MENU
                || state == GameState.PAUSED) {

            drawDarkBackground(g2);

        } else if (state == GameState.LOSE) {

            drawOverlay(
                g2,
                "GAME OVER",
                "Press R to restart"
            );

        } else if (state == GameState.WIN) {

            drawOverlay(
                g2,
                "VICTORY",
                "Press R to restart"
            );
        }

        g2.dispose();
    }

    // =============================
    // DRAW OVERLAYS
    // =============================

    private void drawDarkBackground(Graphics2D g2) {

        g2.setColor(new Color(0, 0, 0, 150));

        g2.fillRect(
            0, 0,
            getWidth(),
            getHeight()
        );
    }

    private void drawOverlay(
            Graphics2D g2,
            String title,
            String message) {

        drawDarkBackground(g2);

        g2.setColor(Color.WHITE);

        g2.setFont(
            new Font("Arial", Font.BOLD, 40)
        );

        int titleX =
            (getWidth()
            - g2.getFontMetrics().stringWidth(title)) / 2;

        g2.drawString(
            title,
            titleX,
            getHeight() / 2
        );

        g2.setFont(
            new Font("Arial", Font.PLAIN, 18)
        );

        int messageX =
            (getWidth()
            - g2.getFontMetrics().stringWidth(message)) / 2;

        g2.drawString(
            message,
            messageX,
            getHeight() / 2 + 35
        );
    }

    
// =============================
// TOWER SELECTION MENU
// =============================

private void showTowerMenu(int mouseX, int mouseY) {

    closeTowerMenu();

    towerMenu = new JPopupMenu();

    BuildSpot spot = selectedSpot;

    for (TowerType type : TowerType.values()) {

        JMenuItem item = new JMenuItem(
            type.name() + " Tower - "
            + type.getCost() + "G"
        );

        item.setEnabled(
            gameManager.getPlayer()
                       .canAfford(type.getCost())
        );

        item.addActionListener(e -> {

            boolean success =
                gameManager.buildTower(type, spot);

            if (success) {

                System.out.println(
                    "Tower built successfully!"
                );

            } else {

                System.out.println(
                    "Unable to build tower."
                );
            }

            selectedSpot = null;

            repaint();
        });

        towerMenu.add(item);
    }

    towerMenu.show(this, mouseX, mouseY);
}

// CLOSE TOWER MENU

private void closeTowerMenu() {

    if (towerMenu != null) {

        towerMenu.setVisible(false);

        towerMenu = null;
    }
}

}
