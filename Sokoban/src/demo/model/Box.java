package demo.model;

public class Box {
    private final String id;
    private final boolean recursive;
    private final String innerSpaceId;

    public Box(String id, boolean recursive, String innerSpaceId) {
        this.id = id;                       // Unique identifier for the box, used for tracking and referencing.
        this.recursive = recursive;         // Indicates whether the box contains another space (i.e., is a "recursive" box).
        this.innerSpaceId = innerSpaceId;   // If recursive is true, this is the ID of the inner space contained within the box; otherwise, it can be null or empty.
    }

    public String id() {
        return id;
    }

    public boolean recursive() {
        return recursive;
    }

    public String innerSpaceId() {
        return innerSpaceId;
    }
}

