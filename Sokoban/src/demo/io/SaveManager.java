package demo.io;

import demo.core.GameEngine;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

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
        builder.append("TODO_SAVE_FIELDS=LEVEL,PLAYER,BOXES,HISTORY").append('\n');
        builder.append('\n');

        Files.write(path, builder.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static void load(Path path, GameEngine engine) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0).trim())) {
            throw new IllegalArgumentException("Invalid save file format.");
        }

        // TODO[Load/Restore - 5 pts]:
        // Parse saved fields and restore level, player, boxes, steps, and history.
        // Call engine.setLevel(...) and engine.loadState(...) after parsing.

        // TODO[Validation - 5 pts]:
        // Reject invalid files, such as:
        // - unexpected board/space dimensions,
        // - out-of-bounds or overlapping positions,
        // - impossible move history that cannot be replayed.

        throw new UnsupportedOperationException("TODO: implement full load & validation logic.");
    }
}
