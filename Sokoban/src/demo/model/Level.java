package demo.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Level {
    private final String name;  // Level name, e.g., "Easy", "Medium", "Hard"
    private final String rootSpaceId;  // ID of the root space (main board) where the player starts
    private final Map<String, Space> spaces;  // Map of space ID to Space object, representing all spaces in the level (including nested spaces inside boxes)
    private final Map<String, Box> boxes;  // Map of box ID to Box object, representing all boxes in the level
    private final Position playerStart; // Starting position of the player on the root space
    private final Map<String, Position> boxStartPositions;  // Map of box ID to its starting position on the root space

    public Level(
            String name,
            String rootSpaceId,
            Map<String, Space> spaces,
            Map<String, Box> boxes,
            Position playerStart,
            Map<String, Position> boxStartPositions
    ) {
        this.name = name;
        this.rootSpaceId = rootSpaceId;
        this.spaces = Collections.unmodifiableMap(new HashMap<>(spaces));
        this.boxes = Collections.unmodifiableMap(new HashMap<>(boxes));
        this.playerStart = playerStart;
        this.boxStartPositions = Collections.unmodifiableMap(new HashMap<>(boxStartPositions));
    }

    public String name() {
        return name;
    }

    public String rootSpaceId() {
        return rootSpaceId;
    }

    public Map<String, Space> spaces() {
        return spaces;
    }

    public Map<String, Box> boxes() {
        return boxes;
    }

    public Position playerStart() {
        return playerStart;
    }

    public Map<String, Position> boxStartPositions() {
        return boxStartPositions;
    }

    public Space getSpace(String spaceId) {
        Space space = spaces.get(spaceId);
        if (space == null) {
            throw new IllegalArgumentException("Unknown space: " + spaceId);
        }
        return space;
    }
}

