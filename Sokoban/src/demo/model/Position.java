package demo.model;

import java.util.Objects;

public class Position {
    public final String spaceId; // ID of the space (board) where this position is located, e.g., "root" for main board, or box ID if inside a box.
    public final int x;  // X coordinate of the position on the space, with (0,0) typically being the top-left corner.
    public final int y;  // Y coordinate of the position on the space, with (0,0) typically being the top-left corner.

    public Position(String spaceId, int x, int y) {
        this.spaceId = spaceId;
        this.x = x;
        this.y = y;
    }

    public Position move(Direction direction) {
        return new Position(spaceId, x + direction.dx, y + direction.dy);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Position)) {
            return false;
        }
        Position position = (Position) other;
        return x == position.x && y == position.y && Objects.equals(spaceId, position.spaceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(spaceId, x, y);
    }

    @Override
    public String toString() {
        return spaceId + "," + x + "," + y;
    }
}

