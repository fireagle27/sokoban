package demo.ui;

import demo.core.GameEngine;
import demo.io.SaveManager;
import demo.model.Direction;
import demo.model.Space;
import demo.model.TileType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Path;

public class MainFrame extends JFrame {
    private final GameEngine engine;
    private final BoardPanel boardPanel;
    private final JLabel levelLabel;
    private final JLabel obstacleLabel;
    private final JLabel boxCountLabel;
    private final JLabel stepsLabel;
    private final JLabel boxStatsLabel;
    private final JLabel winLabel;

    public MainFrame() {
        super("demo - CS110 Project");
        this.engine = new GameEngine("easy");
        this.boardPanel = new BoardPanel(engine);
        this.levelLabel = new JLabel();
        this.obstacleLabel = new JLabel();
        this.boxCountLabel = new JLabel();
        this.stepsLabel = new JLabel();
        this.boxStatsLabel = new JLabel();
        this.winLabel = new JLabel("", SwingConstants.CENTER);

        setLayout(new BorderLayout(8, 8));
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(820, 620);
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                safeExit();
            }
        });

        setJMenuBar(buildMenuBar());
        add(boardPanel, BorderLayout.CENTER);
        add(buildSidePanel(), BorderLayout.EAST);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        registerKeyboard();
        refreshUi();
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu levelMenu = new JMenu("Level");
        JMenuItem easy = new JMenuItem("Easy");
        JMenuItem medium = new JMenuItem("Medium");
        JMenuItem hard = new JMenuItem("Hard");
        easy.addActionListener(e -> switchLevel("easy"));
        medium.addActionListener(e -> switchLevel("medium"));
        hard.addActionListener(e -> switchLevel("hard"));
        levelMenu.add(easy);
        levelMenu.add(medium);
        levelMenu.add(hard);

        JMenu gameMenu = new JMenu("Game");
        JMenuItem save = new JMenuItem("Save");
        JMenuItem load = new JMenuItem("Load");
        JMenuItem restart = new JMenuItem("Restart");
        JMenuItem exit = new JMenuItem("Exit");
        save.addActionListener(e -> saveGame());
        load.addActionListener(e -> loadGame());
        restart.addActionListener(e -> restartGame());
        exit.addActionListener(e -> safeExit());
        gameMenu.add(save);
        gameMenu.add(load);
        gameMenu.add(restart);
        gameMenu.add(exit);

        menuBar.add(levelMenu);
        menuBar.add(gameMenu);
        return menuBar;
    }

    private JPanel buildSidePanel() {
        JPanel side = new JPanel(new GridLayout(0, 1, 0, 12));
        side.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        levelLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        obstacleLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        boxCountLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        stepsLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        boxStatsLabel.setFont(new Font("Dialog", Font.BOLD, 15));
        winLabel.setFont(new Font("Dialog", Font.BOLD, 16));

        JButton restartButton = new JButton("Restart");
        restartButton.addActionListener(e -> restartGame());

        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(e -> saveGame());

        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(e -> loadGame());

        JButton exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> safeExit());

        side.add(levelLabel);
        side.add(obstacleLabel);
        side.add(boxCountLabel);
        side.add(stepsLabel);
        side.add(boxStatsLabel);
        side.add(winLabel);
        side.add(restartButton);
        side.add(saveButton);
        side.add(loadButton);
        side.add(exitButton);

        return side;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));
        panel.add(new JLabel("Use arrow keys to move. Red border means box can be pushed."));
        return panel;
    }

    private void registerKeyboard() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                Direction direction;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        direction = Direction.UP;
                        break;
                    case KeyEvent.VK_DOWN:
                        direction = Direction.DOWN;
                        break;
                    case KeyEvent.VK_LEFT:
                        direction = Direction.LEFT;
                        break;
                    case KeyEvent.VK_RIGHT:
                        direction = Direction.RIGHT;
                        break;
                    default:
                        direction = null;
                        break;
                }

                if (direction != null) {
                    engine.move(direction);
                    refreshUi();
                }
            }
        });
    }

    private void refreshUi() {
        levelLabel.setText("Difficulty: " + capitalize(engine.level().name()));
        obstacleLabel.setText("Obstacles: " + countInternalWalls());
        boxCountLabel.setText("Boxes: " + engine.totalBoxes());
        // TODO[Game Stats - 3 pts]:
        // Show real-time step count and box placement status, e.g.:
        // - total steps
        // - on-storage boxes / total boxes
        stepsLabel.setText("Steps: TODO");
        boxStatsLabel.setText("On Storage: TODO");
        winLabel.setText(engine.isWin() ? "WIN" : "");
        boardPanel.repaint();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }


    private int countInternalWalls() {
        Space root = engine.level().getSpace(engine.level().rootSpaceId());
        int count = 0;
        for (int y = 1; y < root.height() - 1; y++) {
            for (int x = 1; x < root.width() - 1; x++) {
                if (root.tileAt(x, y) == TileType.WALL) {
                    count++;
                }
            }
        }
        return count;
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1).toLowerCase();
    }

    private void switchLevel(String levelName) {
        engine.setLevel(levelName);
        refreshUi();
    }

    private void restartGame() {
        engine.restart();
        refreshUi();
    }

    private void saveGame() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        try {
            SaveManager.save(path, engine);
            JOptionPane.showMessageDialog(this, "存档成功: " + path);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "存档失败: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadGame() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path path = chooser.getSelectedFile().toPath();
        try {
            SaveManager.load(path, engine);
            refreshUi();
            JOptionPane.showMessageDialog(this, "读档成功: " + path);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "读档失败: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void safeExit() {
        // TODO[Restart/Safe Exit - 3 pts]:
        // Implement a robust safe-exit flow:
        // 1) ask confirmation on window close/menu exit,
        // 2) optionally handle unsaved progress,
        // 3) terminate gracefully.
        dispose();
    }
}

