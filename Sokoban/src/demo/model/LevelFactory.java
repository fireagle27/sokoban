package demo.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class LevelFactory {
    private LevelFactory() {
    }

    public static Level createEasy() {
        DifficultyConfig config = new DifficultyConfig("easy");
        config.internalWalls = new int[][] {
            {2, 2}, {2, 3}
        };
        config.storageTiles = new int[][] {
            {7, 4}
        };
        config.innerStorageTiles = new int[][] {
            {2, 0}, {4, 2}
        };
        config.checkpoint = new int[] {8, 7};
        config.normalBoxPositions = new int[][] {
            {4, 2}, {3, 3}
        };
        return buildLevel(config);
    }

    public static Level createMedium() {
        DifficultyConfig config = new DifficultyConfig("medium");

        // 增加内部墙壁数量（由Easy的2处增加至4处）
        config.internalWalls = new int[][] {
                {2, 2}, {2, 3}, {6, 2}, {6, 3}
        };

        // 普通箱子增加到3个（总箱子数变为4个）
        // 选点均已避开玩家初始点(1,1)、递归箱(4,5)及上方墙壁，防止触发重叠异常
        config.normalBoxPositions = new int[][] {
                {4, 2}, {3, 3}, {6, 4}
        };

        // 对应规则：保证总箱子数 = 总存储点数。
        // 内部存储点有2个，外部存储点2个
        config.storageTiles = new int[][] {
                {7, 4}, {7, 5}
        };

        // 递归箱内部存储点
        config.innerStorageTiles = new int[][] {
                {2, 0}, {4, 2}
        };

        // 设置主空间检查点位置
        config.checkpoint = new int[] {8, 7};

        return buildLevel(config);
    }

    public static Level createHard() {

        DifficultyConfig config = new DifficultyConfig("hard");

        //大幅增加内部墙壁，形成更狭窄的通道和障碍（共6处墙壁）
        config.internalWalls = new int[][] {
                {2, 2}, {2, 3}, {6, 2}, {6, 3}, {4, 7}, {5, 7}
        };

        // 递进点 2：普通箱子增加到 4 个
        config.normalBoxPositions = new int[][] {
                {4, 2}, {3, 3}, {6, 4}, {3, 6}
        };

        // 内部存储点有2个，外部存储点3个
        config.storageTiles = new int[][] {
                {7, 4}, {7, 5}, {7, 6}
        };

        // 维持原有的递归箱内部存储点配置
        config.innerStorageTiles = new int[][] {
                {2, 0}, {4, 2}
        };

        // 设置主空间检查点位置
        config.checkpoint = new int[] {8, 7};

        return buildLevel(config);
    }

    public static Level createByName(String name) {
        String normalized = name.toLowerCase();
        if ("easy".equals(normalized)) {
            return createEasy();
        }
        if ("medium".equals(normalized)) {
            return createMedium();
        }
        if ("hard".equals(normalized)) {
            return createHard();
        }
        throw new IllegalArgumentException("Unknown level: " + name);
    }

    private static Level buildLevel(DifficultyConfig config) {
        Map<String, Space> spaces = new HashMap<>();
        Map<String, Box> boxes = new HashMap<>();
        Map<String, Position> boxPositions = new HashMap<>();

        TileType[][] rootTiles = fullFloor(10, 10);
        addOuterWall(rootTiles);
        rootTiles[9][5] = TileType.FLOOR; // Bottom gap for exiting ROOT to default 5x5 blank space.

        paintTiles(rootTiles, config.storageTiles, TileType.STORAGE);
        rootTiles[1][7] = TileType.WALL;
        rootTiles[config.checkpoint[1]][config.checkpoint[0]] = TileType.CHECKPOINT;

        paintTiles(rootTiles, config.internalWalls, TileType.WALL);

        Space root = new Space("ROOT", 10, 10, rootTiles, null, -1, -1);
        spaces.put(root.id(), root);

        Box recursiveBox = new Box("RB1", true, "RB1");
        boxes.put(recursiveBox.id(), recursiveBox);
        boxPositions.put(recursiveBox.id(), new Position("ROOT", 4, 5));

        TileType[][] rbTiles = fullFloor(5, 5);
        addOuterWall(rbTiles);
        rbTiles[0][2] = TileType.FLOOR; // entrance
        rbTiles[4][2] = TileType.FLOOR; // exit
        rbTiles[2][4] = TileType.FLOOR; // side opening
        paintTiles(rbTiles, config.innerStorageTiles, TileType.STORAGE);
        rbTiles[2][2] = TileType.FLOOR;
        rbTiles[1][3] = TileType.CHECKPOINT;
        rbTiles[1][1] = TileType.WALL;
        rbTiles[3][3] = TileType.WALL;
        Space rbSpace = new Space("RB1", 5, 5, rbTiles, "ROOT", 4, 5, 2, 0, 4, 2);
        spaces.put(rbSpace.id(), rbSpace);

        for (int index = 1; index <= config.normalBoxPositions.length; index++) {
            String id = "B" + index;
            boxes.put(id, new Box(id, false, null));
            int[] p = config.normalBoxPositions[index - 1];
            boxPositions.put(id, new Position("ROOT", p[0], p[1]));
        }

        Position playerStart = new Position("ROOT", 1, 1);
        validateInitialLayout(spaces, playerStart, boxPositions);
        return new Level(config.name, "ROOT", spaces, boxes, playerStart, boxPositions);
    }

    private static void paintTiles(TileType[][] tiles, int[][] points, TileType tileType) {
        for (int[] point : points) {
            int x = point[0];
            int y = point[1];
            tiles[y][x] = tileType;
        }
    }

    private static void validateInitialLayout(Map<String, Space> spaces, Position playerStart, Map<String, Position> boxPositions) {
        ensureOnFloor(spaces, playerStart, "player");

        Set<String> occupied = new HashSet<>();
        occupied.add(playerStart.toString());

        for (Map.Entry<String, Position> entry : boxPositions.entrySet()) {
            Position position = entry.getValue();
            ensureOnFloor(spaces, position, "box " + entry.getKey());
            String key = position.toString();
            if (occupied.contains(key)) {
                throw new IllegalStateException("Overlapping initial entities at " + key);
            }
            occupied.add(key);
        }
    }

    private static void ensureOnFloor(Map<String, Space> spaces, Position position, String role) {
        Space space = spaces.get(position.spaceId);
        if (space == null) {
            throw new IllegalStateException("Unknown space for " + role + ": " + position.spaceId);
        }
        if (!space.inBounds(position.x, position.y)) {
            throw new IllegalStateException("Out-of-bounds initial position for " + role + ": " + position);
        }
        if (space.isWall(position.x, position.y)) {
            throw new IllegalStateException("Initial position inside wall for " + role + ": " + position);
        }
    }

    private static TileType[][] fullFloor(int width, int height) {
        TileType[][] tiles = new TileType[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = TileType.FLOOR;
            }
        }
        return tiles;
    }

    private static void addOuterWall(TileType[][] tiles) {
        int height = tiles.length;
        int width = tiles[0].length;
        for (int x = 0; x < width; x++) {
            tiles[0][x] = TileType.WALL;
            tiles[height - 1][x] = TileType.WALL;
        }
        for (int y = 0; y < height; y++) {
            tiles[y][0] = TileType.WALL;
            tiles[y][width - 1] = TileType.WALL;
        }
    }

    private static class DifficultyConfig {
        private final String name;
        private int[][] internalWalls;
        private int[][] storageTiles;
        private int[][] innerStorageTiles;
        private int[] checkpoint;
        private int[][] normalBoxPositions;

        private DifficultyConfig(String name) {
            this.name = name;
        }
    }
}

