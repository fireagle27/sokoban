package demo.model;

public enum TileType {
    FLOOR,          // Walkable tile where the player and boxes can move.
    WALL,           // Impassable tile that blocks movement.
    STORAGE,        // Tile where boxes can be stored.
    CHECKPOINT      // Tile that marks a checkpoint for the player.
}

