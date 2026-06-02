package demo.io;

import demo.core.GameEngine;
import demo.model.Direction;
import demo.model.Position;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Teaching template version for save/load (15 pts section).
 *
 * TODO targets for students:
 * 1) Save level object positions + move history to local text file (5 pts).
 * 2) Load and restore all boxes/player/game state correctly (5 pts).
 * 3) Validate corrupted/invalid files (board size, impossible moves, etc.) (5 pts).
 */
public final class SaveManager {
    private static final String HEADER = "DEMO_SAVE_V1";

    private SaveManager() {
    }

    public static void save(Path path, GameEngine engine) throws IOException {

        // TODO[Save - 5 pts]:
        // Persist at least:
        // - level identity,
        // - all object positions,
        // - move history.
        // Use a clear text format that is easy to debug and parse.
        StringBuilder builder = new StringBuilder();
        builder.append(HEADER).append('\n');

        //难度
        builder.append("LEVEL=").append(engine.level().name()).append('\n');

        //计步
        builder.append("STEPS=").append(engine.steps()).append('\n');

        //玩家位置（spaceId,x,y）
        Position playerPos = engine.player();
        builder.append("PLAYER=").append(playerPos.spaceId).append(",")
                .append(playerPos.x).append(",")
                .append(playerPos.y).append('\n');

        //所有箱子位置
        Map<String, Position> boxes = engine.boxPositions();
        builder.append("BOX_COUNT=").append(boxes.size()).append('\n');
        for (Map.Entry<String, Position> entry : boxes.entrySet()) {
            Position boxPos = entry.getValue();
            //格式:BOX_id=spaceId,x,y
            builder.append("BOX_").append(entry.getKey()).append("=")
                    .append(boxPos.spaceId).append(",")
                    .append(boxPos.x).append(",")
                    .append(boxPos.y).append('\n');
        }

        //历史移动轨迹 (Move History -> 转为 UUDDLRLR 纯字符流)
        builder.append("HISTORY=").append(engine.historyAsString()).append('\n');

        Files.write(path, builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void load(Path path, GameEngine engine) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0).trim())) {
            throw new IllegalArgumentException("Invalid save file format.");
        }

        String levelName = null;
        Position player = null;
        int steps = 0;
        String historyStr = "";
        Map<String, Position> boxes = new LinkedHashMap<>();

        for (String line : lines) {
            if (line.isEmpty()) continue;
            if (line.startsWith("LEVEL=")) {
                levelName = line.substring(6).trim();
            } else if (line.startsWith("PLAYER=")) {
                String[] parts = line.substring(7).trim().split(",");
                player = new Position(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            } else if (line.startsWith("STEPS=")) {
                steps = Integer.parseInt(line.substring(6).trim());
            } else if (line.startsWith("HISTORY=")) {
                historyStr = line.substring(8).trim();
            } else if (line.startsWith("BOX_") && !line.startsWith("BOX_COUNT=")) {
                int eqIndex = line.indexOf('=');
                if (eqIndex != -1) {
                    String boxId = line.substring(4, eqIndex); // 提取出 "B1" 或 "RB1"
                    String[] posParts = line.substring(eqIndex + 1).split(",");
                    if (posParts.length != 3) {
                        throw new IllegalArgumentException("Corrupted box data for " + boxId);
                    }
                    boxes.put(boxId, new Position(posParts[0], Integer.parseInt(posParts[1]), Integer.parseInt(posParts[2])));
                }


            }
        }

        // 恢复状态
        engine.setLevel(levelName);
        List<Direction> history = new ArrayList<>();
        for (char c : historyStr.toCharArray()) {
            history.add(Direction.fromCode(c));
        }
        engine.loadState(player, boxes, steps, history);
    }
}
