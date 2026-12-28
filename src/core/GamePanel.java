package core;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

import map.BuildSpot;
import ui.HUD;
import ui.MainMenu;
import ui.PauseMenu;
import tower.Tower;

public class GamePanel extends JPanel {

    // Attributes
    private final GameManager gameManager;
    private final HUD hud;

    private BuildSpot selectedSpot;
    private JPopupMenu towerMenu;

    private final Timer timer;
    private long lastTime;
    private String status = "Build towers, then start wave 1.";
    private final Rectangle waveButton = new Rectangle(670, 74, 215, 35);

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
        status = "Build or upgrade towers, then start the next wave.";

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
                    if (waveButton.contains(e.getPoint())) {
                        startWave();
                        return;
                    }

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

        startWave();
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

        if (selectedSpot != null && gameManager.getState() == GameState.PLAYING) {
            Tower tower = gameManager.getTower(selectedSpot);
            if (tower != null) {
                int r = (int)tower.getRange();
                g2.setColor(new Color(255,255,255,45));
                g2.fillOval(tower.getX()-r,tower.getY()-r,2*r,2*r);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1));
                g2.drawOval(tower.getX()-r,tower.getY()-r,2*r,2*r);
            }
        }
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

        if (gameManager.getState() == GameState.PLAYING) drawWaveControls(g2);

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
        BuildSpot spot = selectedSpot;
        if (spot == null) return;
        towerMenu = new JPopupMenu();
        Tower tower = gameManager.getTower(spot);
        if (tower == null) {
            for (TowerType type : TowerType.values()) {
                JMenuItem item = new JMenuItem(type.name() + " Tower - " + type.getCost() + "G");
                item.setEnabled(gameManager.getPlayer().canAfford(type.getCost()));
                item.addActionListener(e -> finishAction(gameManager.buildTower(type, spot), "Tower built."));
                towerMenu.add(item);
            }
        } else {
            JMenuItem info = new JMenuItem("Level " + tower.getLevel() + " | Damage " + tower.getDamage());
            info.setEnabled(false);
            towerMenu.add(info);
            JMenuItem upgrade = new JMenuItem(tower.canUpgrade() ? "Upgrade - " + tower.getUpgradeCost() + "G" : "Max level");
            upgrade.setEnabled(tower.canUpgrade() && gameManager.getPlayer().canAfford(tower.getUpgradeCost()));
            upgrade.addActionListener(e -> finishAction(gameManager.upgradeTower(spot), "Tower upgraded."));
            towerMenu.add(upgrade);
            JMenuItem sell = new JMenuItem("Sell +" + tower.getSellValue() + "G");
            sell.addActionListener(e -> finishAction(gameManager.sellTower(spot), "Tower sold."));
            towerMenu.add(sell);
        }
        towerMenu.show(this, mouseX, mouseY);
    }

    private void finishAction(boolean ok, String message) {
        status = ok ? message : "Action unavailable.";
        closeTowerMenu();
        selectedSpot = null;
        repaint();
    }

    private void startWave() {
        if (gameManager.getState() != GameState.PLAYING) return;
        closeTowerMenu();
        selectedSpot = null;
        status = gameManager.startNextWave() ? "Wave started." : "Wave already running or complete.";
        repaint();
    }

    private void drawWaveControls(Graphics2D g) {
        Graphics2D copy = (Graphics2D)g.create();
        try {
            boolean running = gameManager.isWaveRunning();
            copy.setColor(running ? new Color(90,90,80) : new Color(45,80,43));
            copy.fillRoundRect(waveButton.x,waveButton.y,waveButton.width,waveButton.height,10,10);
            copy.setColor(Color.WHITE);
            copy.setFont(new Font("SansSerif",Font.BOLD,14));
            copy.drawString(running ? "WAVE IN PROGRESS" : "START NEXT WAVE (W)",waveButton.x+15,waveButton.y+22);
            copy.setColor(new Color(30,35,30,210));
            copy.fillRoundRect(12, 565, 875, 27, 8, 8);
            copy.setColor(Color.WHITE);
            copy.setFont(new Font("SansSerif",Font.PLAIN,13));
            copy.drawString(status + (running ? "" : "   Ready for next wave."), 24, 583);
        } finally { copy.dispose(); }
    }

    private void closeTowerMenu() {
        if (towerMenu != null) {
            towerMenu.setVisible(false);
            towerMenu = null;
        }
    }
}
