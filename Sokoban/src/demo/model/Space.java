package demo.model;

import java.util.Arrays;

public class Space {
    private final String id;  // Unique identifier for the space, e.g., "root" for the main board, or box ID if it's a nested space inside a box.
    private final int width;  // Width of the space (number of columns).
    private final int height;  // Height of the space (number of rows).
    private final TileType[][] tiles;  // 2D array representing the layout of the space, where each cell can be FLOOR, WALL, STORAGE, CHECKPOINT, etc.
    private final String parentSpaceId;  // ID of the parent space that contains this space, e.g., "root" for spaces on the main board, or box ID if this space is inside a box.
    private final int anchorX;  // X coordinate of the anchor point where this space is attached to its parent space. For spaces on the main board, this can be (0,0) or any fixed point.
    private final int anchorY;  // Y coordinate of the anchor point where this space is attached to its parent space. For spaces on the main board, this can be (0,0) or any fixed point.
    private final int entranceX;  // X coordinate of the entrance point to the space.
    private final int entranceY;  // Y coordinate of the entrance point to the space.
    private final int exitX;  // X coordinate of the exit point from the space.
    private final int exitY;  // Y coordinate of the exit point from the space.

    public Space(String id, int width, int height, TileType[][] tiles, String parentSpaceId, int anchorX, int anchorY) {
        this(id, width, height, tiles, parentSpaceId, anchorX, anchorY, -1, -1, -1, -1);
    }

    public Space(
            String id,
            int width,
            int height,
            TileType[][] tiles,
            String parentSpaceId,
            int anchorX,
            int anchorY,
            int entranceX,
            int entranceY,
            int exitX,
            int exitY
    ) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.tiles = new TileType[height][width];
        for (int row = 0; row < height; row++) {
            this.tiles[row] = Arrays.copyOf(tiles[row], width);
        }
        this.parentSpaceId = parentSpaceId;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.entranceX = entranceX;
        this.entranceY = entranceY;
        this.exitX = exitX;
        this.exitY = exitY;
    }

    public String id() {
        return id;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public String parentSpaceId() {
        return parentSpaceId;
    }

    public int anchorX() {
        return anchorX;
    }

    public int anchorY() {
        return anchorY;
    }

    public boolean hasEntrance() {
        return inBounds(entranceX, entranceY);
    }

    public int entranceX() {
        return entranceX;
    }

    public int entranceY() {
        return entranceY;
    }

    public boolean hasExit() {
        return inBounds(exitX, exitY);
    }

    public int exitX() {
        return exitX;
    }

    public int exitY() {
        return exitY;
    }

    public boolean isEntrance(int x, int y) {
        return hasEntrance() && entranceX == x && entranceY == y;
    }

    public boolean isExit(int x, int y) {
        return hasExit() && exitX == x && exitY == y;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public TileType tileAt(int x, int y) {
        return tiles[y][x];
    }

    public boolean isWall(int x, int y) {
        return tileAt(x, y) == TileType.WALL;
    }

    public boolean isStorage(int x, int y) {
        return tileAt(x, y) == TileType.STORAGE;
    }

    public boolean isCheckpoint(int x, int y) {
        return tileAt(x, y) == TileType.CHECKPOINT;
    }
}

