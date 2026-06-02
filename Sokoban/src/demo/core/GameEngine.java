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

        //预测前进点
        Position nextPlayerPos=player.move(direction);
        Space currentSpace=level.getSpace(player.spaceId);

        //碰撞检测（墙）
        if (!currentSpace.inBounds(nextPlayerPos.x, nextPlayerPos.y) || currentSpace.isWall(nextPlayerPos.x, nextPlayerPos.y)) {
            return false;
        }
        //推箱子
        List<String> boxesToPush=new ArrayList<>();
        Position checkPos=nextPlayerPos;//移动位置的箱子
        String encounteredBoxedId=findBoxAt(checkPos);//移动方向检测

        Position top=checkPos;//用来标记最前端箱子前端的位置

        while(encounteredBoxedId!=null){
            boxesToPush.add(encounteredBoxedId);//加箱子
            checkPos=checkPos.move(direction);//向前
            top=checkPos;
            encounteredBoxedId=findBoxAt(checkPos);//检测箱子
        }

        if(!boxesToPush.isEmpty()){
            Space targetSpace=level.getSpace(top.spaceId);
            //判断能否移动
            if(!targetSpace.inBounds(top.x, top.y)||targetSpace.isWall(top.x, top.y)){
                return false;
            }
            //移动
            for (int i = boxesToPush.size() - 1; i >= 0; i--) {
                String bId = boxesToPush.get(i);
                Position currentBoxPos = boxPositions.get(bId);
                boxPositions.put(bId, currentBoxPos.move(direction));
            }
        }

        // done TODO[Core Rule]: implement full movement logic:
        // 1) player movement to empty tile
        // 2) push one or multiple boxes
        Position before = player;
        Position target = resolveStep(before, direction);
        if (target == null||target.equals(before)) {
            return false;
        }

        player = nextPlayerPos;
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
        //if判断墙
        if(current.isWall(nx, ny)|| !current.inBounds(nx,ny)){
            return from;
        }
        // done TODO[Wall Collision]: this teaching template currently allows walking through walls.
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
        for (Space space : level.spaces().values()) {
            for (int y = 0; y < space.height(); y++) {
                for (int x = 0; x < space.width(); x++) {
                    if (space.isStorage(x, y)) {
                        Position pos = new Position(space.id(), x, y);
                        if (findBoxAt(pos) == null) {
                            return false;   // 存在未被箱子占据的存储点
                        }
                    }
                }
            }
        }
        // done TODO[Win Condition]: implement full condition:
        // - all required storage positions occupied
        // - player reaches checkpoint
        Space playerSpace = level.getSpace(player.spaceId);
        return playerSpace.isCheckpoint(player.x, player.y);
    }

    public List<String> movableBoxesInCurrentSpace() {
        List<String> result = new ArrayList<>();
        String currentSpaceId = player.spaceId;

        // 遍历所有箱子
        for (Map.Entry<String, Position> entry : boxPositions.entrySet()) {
            String boxId = entry.getKey();
            Position boxPos = entry.getValue();

            // 只处理与玩家处于同一个空间的箱子
            if (!boxPos.spaceId.equals(currentSpaceId)) {
                continue;
            }

            boolean canMoveInAnyDirection = false;
            // 尝试上下左右四个方向
            for (Direction dir : Direction.values()) {
                Position checkPos = boxPos.move(dir);

                // 如果前方连续有箱子，顺着链条找到末尾后的一格
                while (findBoxAt(checkPos) != null) {
                    checkPos = checkPos.move(dir);
                }

                // 检查链条末尾的空间是否可达（在范围内且不是墙）
                Space space = level.getSpace(checkPos.spaceId);
                if (space.inBounds(checkPos.x, checkPos.y) && !space.isWall(checkPos.x, checkPos.y)) {
                    canMoveInAnyDirection = true;
                    break;
                }
            }

            if (canMoveInAnyDirection) {
                result.add(boxId); // 只要有一个方向推得动，就标记为可移动
            }
        }
        return result;
        // TODO[UI Hint]: return movable box IDs for highlight.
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
