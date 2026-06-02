package demo.ui;

import demo.core.GameEngine;
import demo.io.SaveManager;
import demo.model.Direction;
import demo.model.Space;
import demo.model.TileType;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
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
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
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
    private final JLabel failLabel;
    private Clip backgroundMusic;  // 背景音乐对象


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
        this.failLabel = new JLabel("", SwingConstants.CENTER);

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
        startBackgroundMusic();
    }

    private void startBackgroundMusic() {
        try {
            // 本地音乐文件（把 bgmusic.wav 放在项目根目录）
            String musicPath = "7lque-31xhr.wav";
            File musicFile = new File(musicPath);

            if (musicFile.exists()) {
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(musicFile);
                backgroundMusic = AudioSystem.getClip();
                backgroundMusic.open(audioIn);
                backgroundMusic.loop(Clip.LOOP_CONTINUOUSLY);  // 循环播放
                System.out.println("背景音乐加载成功: " + musicPath);
            } else {
                System.out.println("未找到音乐文件: " + musicPath + "，游戏无背景音乐");
            }

        } catch (Exception e) {
            System.out.println("背景音乐加载失败: " + e.getMessage());
            // 音乐加载失败不影响游戏运行
        }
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

        failLabel.setFont(new Font("Dialog", Font.BOLD, 18));
        failLabel.setForeground(java.awt.Color.RED);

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
        side.add(failLabel);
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
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                // 游戏失败时禁止移动
                if (engine.isFailed()) {
                    return;
                }

                Direction direction = null;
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
        stepsLabel.setText("Steps: " + engine.steps());

        int onStorage = engine.countBoxesOnStorage();
        boxStatsLabel.setText("On Storage: " + onStorage + " / " + engine.totalBoxes());

        if (engine.isFailed()) {
            winLabel.setText("");
            failLabel.setText("GAME FAILED - No moves available!");
        } else if (engine.isWin()) {
            winLabel.setText("WIN");
            failLabel.setText("");
        } else {
            winLabel.setText("");
            failLabel.setText("");
        }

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
        int confirm = JOptionPane.showConfirmDialog(this, "确定要退出吗？", "确认退出", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
}