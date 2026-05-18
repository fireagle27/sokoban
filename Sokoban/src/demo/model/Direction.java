package demo.model;

public enum Direction {
    UP(0, -1, 'U'),
    DOWN(0, 1, 'D'),
    LEFT(-1, 0, 'L'),
    RIGHT(1, 0, 'R');

    public final int dx;  // change in x-coordinate when moving in this direction.
    public final int dy;  // change in y-coordinate when moving in this direction.
    public final char code;  // character code representing this direction, used for parsing user input and saving/loading game state.

    Direction(int dx, int dy, char code) {
        this.dx = dx;
        this.dy = dy;
        this.code = code;
    }

    public static Direction fromCode(char code) {
        for (Direction direction : values()) {
            if (direction.code == Character.toUpperCase(code)) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Unknown direction code: " + code);
    }
}

