package demo.core;

import demo.model.Direction;
import demo.model.Level;
import demo.model.LevelFactory;
import demo.model.Position;
import demo.model.Space;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Teaching template version.
 *
 * This class keeps a runnable framework but intentionally leaves key logic as TODOs,
 * so freshmen can implement core project requirements by themselves.
 */
public class GameEngine {
    private Level level;  // current level data, including map layout and initial positions.
    private Position player;  // current position of the player.
    private Map<String, Position> boxPositions;  // current positions of boxes, keyed by box ID for easy lookup and updates.
    private final List<Direction> history;  // history of player moves, used for undo functionality and save/load.
    private int steps;  // count of steps taken, used for display.

    public GameEngine(String levelName) {
        this(LevelFactory.createByName(levelName));
    }

    public GameEngine(Level level) {
        this.level = level;
        this.player = level.playerStart();
        this.boxPositions = new LinkedHashMap<>(level.boxStartPositions());
        this.history = new ArrayList<>();
        this.steps = 0;   
    }

    public void setLevel(String levelName) {
        this.level = LevelFactory.createByName(levelName);
        restart();
    }

    public void restart() {
        this.player = level.playerStart();
        this.boxPositions = new LinkedHashMap<>(level.boxStartPositions());
        this.history.clear();
        this.steps = 0;
    }
    
    /*
        given a direction, attempt to move the player in that direction.
     */
    public boolean move(Direction direction) {
        // TODO[Core Rule]: implement full movement logic:
        // 1) player movement to empty tile
        // 2) push one or multiple boxes
        Position before = player;
        Position target = resolveStep(before, direction);
        if (target == null) {
            return false;
        }
        player = target;
        steps++;
        history.add(direction);
        return true;
    }

    /*
       given a position and a direction, calculate the next position if the player moves in that direction.
       this method should check for wall collision or box pushing, otherwise it may return an out-of-bounds or invalid position. 
    */ 
    private Position resolveStep(Position from, Direction direction) {
        Space current = level.getSpace(from.spaceId);
        int nx = from.x + direction.dx;
        int ny = from.y + direction.dy;
        // TODO[Wall Collision]: this teaching template currently allows walking through walls.
        // Update this part so movement is blocked when target tile is a wall.
        return new Position(from.spaceId, nx, ny);
    }
    
    /*
       find if there's a box at the given position.
     */
    private String findBoxAt(Position position) {
        for (Map.Entry<String, Position> entry : boxPositions.entrySet()) {
            if (entry.getValue().equals(position)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public int countBoxesOnStorage() {
        int count = 0;
        for (Position position : boxPositions.values()) {
            Space space = level.getSpace(position.spaceId);
            if (space.isStorage(position.x, position.y)) {
                count++;
            }
        }
        return count;
    }
    
    /*
       get the total number of boxes in the game.
     */
    public int totalBoxes() {
        return boxPositions.size();
    }

    public boolean isWin() {
        // TODO[Win Condition]: implement full condition:
        // - all required storage positions occupied
        // - player reaches checkpoint
        return false;
    }

    public List<String> movableBoxesInCurrentSpace() {
        // TODO[UI Hint]: return movable box IDs for highlight.
        return Collections.emptyList();
    }

    public String historyAsString() {
        StringBuilder builder = new StringBuilder();
        for (Direction direction : history) {
            builder.append(direction.code);
        }
        return builder.toString();
    }

    public void loadState(Position newPlayer, Map<String, Position> newBoxes, int newSteps, List<Direction> newHistory) {
        this.player = newPlayer;
        this.boxPositions = new LinkedHashMap<>(newBoxes);
        this.steps = newSteps;
        this.history.clear();
        this.history.addAll(newHistory);
    }

    public Level level() {
        return level;
    }

    public Position player() {
        return player;
    }

    public Map<String, Position> boxPositions() {
        return Collections.unmodifiableMap(boxPositions);
    }

    public int steps() {
        return steps;
    }

    public List<Direction> history() {
        return Collections.unmodifiableList(history);
    }
}
