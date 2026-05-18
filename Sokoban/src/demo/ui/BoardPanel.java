package demo.ui;

import demo.core.GameEngine;
import demo.model.Box;
import demo.model.Position;
import demo.model.Space;
import demo.model.TileType;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Map;

public class BoardPanel extends JPanel {
    private final GameEngine engine;

    public BoardPanel(GameEngine engine) {
        this.engine = engine;
        setPreferredSize(new Dimension(520, 520));
        setBackground(new Color(240, 240, 240));
        setFocusable(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2d = (Graphics2D) graphics;

        Space current = engine.level().getSpace(engine.player().spaceId);
        int cell = Math.min(getWidth() / current.width(), getHeight() / current.height());

        drawTiles(g2d, current, cell);
        drawBoxes(g2d, current, cell);
        drawPlayer(g2d, cell);
        drawSpaceLabel(g2d, current);
    }

    private void drawTiles(Graphics2D g2d, Space space, int cell) {
        // TODO[UI Clarity - 3 pts]:
        // Use clearly distinguishable colors for wall/floor/player/box/storage/checkpoint.
        // The current template intentionally uses a simplified palette.
        for (int y = 0; y < space.height(); y++) {
            for (int x = 0; x < space.width(); x++) {
                TileType tile = space.tileAt(x, y);
                switch (tile) {
                    case WALL:
                        g2d.setColor(new Color(67, 67, 67));
                        break;
                    default:
                        g2d.setColor(new Color(226, 214, 190));
                        break;
                }
                g2d.fillRect(x * cell, y * cell, cell, cell);

                if (space.isEntrance(x, y) && !isTopOrRightBoundary(space, x, y)) {
                    g2d.setColor(new Color(255, 245, 130));
                    int tx = x * cell + cell / 4;
                    int ty = y * cell + cell / 6;
                    int[] px = new int[] {tx, tx + cell / 2, tx + cell / 4};
                    int[] py = new int[] {ty + cell / 3, ty + cell / 3, ty};
                    g2d.fillPolygon(px, py, 3);
                }
                if (space.isExit(x, y) && !isTopOrRightBoundary(space, x, y)) {
                    g2d.setColor(new Color(255, 245, 130));
                    int tx = x * cell + cell / 4;
                    int ty = y * cell + cell * 5 / 6;
                    int[] px = new int[] {tx, tx + cell / 2, tx + cell / 4};
                    int[] py = new int[] {ty - cell / 3, ty - cell / 3, ty};
                    g2d.fillPolygon(px, py, 3);
                }

                g2d.setColor(new Color(0, 0, 0, 60));
                g2d.drawRect(x * cell, y * cell, cell, cell);
            }
        }
    }

    private void drawBoxes(Graphics2D g2d, Space space, int cell) {
        // TODO[UI Clarity - 3 pts]:
        // Highlight currently movable boxes (for example: red border or glow effect).
        // This template intentionally skips movable-box highlighting.
        for (Map.Entry<String, Position> entry : engine.boxPositions().entrySet()) {
            Position position = entry.getValue();
            if (!position.spaceId.equals(space.id())) {
                continue;
            }

            String boxId = entry.getKey();
            Box box = engine.level().boxes().get(boxId);
            boolean recursive = box != null && box.recursive();

            int px = position.x * cell + cell / 8;
            int py = position.y * cell + cell / 8;
            int size = cell * 3 / 4;

            g2d.setColor(new Color(164, 110, 57));
            g2d.fillRoundRect(px, py, size, size, 12, 12);

            if (recursive) {
                drawRecursivePreview(g2d, box, px, py, size);
            }
        }
    }

    private void drawRecursivePreview(Graphics2D g2d, Box box, int px, int py, int size) {
        if (box == null || box.innerSpaceId() == null) {
            return;
        }

        Space inner = engine.level().getSpace(box.innerSpaceId());

        int inset = Math.max(4, size / 8);
        int miniX = px + inset;
        int miniY = py + inset;
        int miniSize = size - inset * 2;
        int cellW = Math.max(1, miniSize / inner.width());
        int cellH = Math.max(1, miniSize / inner.height());

        for (int y = 0; y < inner.height(); y++) {
            for (int x = 0; x < inner.width(); x++) {
                int cx = miniX + x * cellW;
                int cy = miniY + y * cellH;
                if (inner.isWall(x, y)) {
                    g2d.setColor(new Color(46, 71, 108));
                } else if (inner.isStorage(x, y)) {
                    g2d.setColor(new Color(244, 186, 86));
                } else if (inner.isCheckpoint(x, y)) {
                    g2d.setColor(new Color(123, 186, 90));
                } else {
                    g2d.setColor(new Color(173, 208, 246));
                }
                g2d.fillRect(cx, cy, cellW, cellH);
            }
        }

        for (Map.Entry<String, Position> entry : engine.boxPositions().entrySet()) {
            Position position = entry.getValue();
            if (!inner.id().equals(position.spaceId)) {
                continue;
            }

            Box innerBox = engine.level().boxes().get(entry.getKey());
            boolean recursiveInner = innerBox != null && innerBox.recursive();
            int bx = miniX + position.x * cellW;
            int by = miniY + position.y * cellH;
            int bw = Math.max(2, cellW - 1);
            int bh = Math.max(2, cellH - 1);

            g2d.setColor(recursiveInner ? new Color(88, 139, 201) : new Color(164, 110, 57));
            g2d.fillRect(bx, by, bw, bh);
            g2d.setColor(new Color(250, 250, 250, 180));
            g2d.drawRect(bx, by, bw, bh);
        }

        g2d.setColor(new Color(235, 245, 255));
        g2d.drawRect(miniX, miniY, inner.width() * cellW, inner.height() * cellH);

        // Visual markers for entrance/exit so players can see interaction points from outside.
        g2d.setColor(new Color(255, 245, 130));
        int marker = Math.max(3, size / 9);
        if (inner.hasEntrance() && !isTopOrRightBoundary(inner, inner.entranceX(), inner.entranceY())) {
            int ex = miniX + inner.entranceX() * cellW + cellW / 2;
            int ey = miniY + inner.entranceY() * cellH + cellH / 2;
            int[] inX = new int[] {ex - marker, ex + marker, ex};
            int[] inY = new int[] {ey + marker, ey + marker, ey - marker};
            g2d.fillPolygon(inX, inY, 3);
        }
        if (inner.hasExit() && !isTopOrRightBoundary(inner, inner.exitX(), inner.exitY())) {
            int ex = miniX + inner.exitX() * cellW + cellW / 2;
            int ey = miniY + inner.exitY() * cellH + cellH / 2;
            int[] outX = new int[] {ex - marker, ex + marker, ex};
            int[] outY = new int[] {ey - marker, ey - marker, ey + marker};
            g2d.fillPolygon(outX, outY, 3);
        }
    }

    private boolean isTopOrRightBoundary(Space space, int x, int y) {
        return y == 0 || x == space.width() - 1;
    }

    private void drawPlayer(Graphics2D g2d, int cell) {
        Position player = engine.player();
        int px = player.x * cell + cell / 6;
        int py = player.y * cell + cell / 6;
        int size = cell * 2 / 3;

        g2d.setColor(new Color(52, 103, 181));
        g2d.fillOval(px, py, size, size);
        g2d.setColor(Color.WHITE);
        g2d.drawOval(px, py, size, size);
    }

    private void drawSpaceLabel(Graphics2D g2d, Space space) {
        g2d.setFont(new Font("Dialog", Font.BOLD, 14));
        g2d.setColor(new Color(20, 20, 20));
        g2d.drawString("Space: " + space.id(), 10, getHeight() - 10);
    }
}

