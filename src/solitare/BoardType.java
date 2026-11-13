package solitare;

// THE THREE BOARD SHAPES THE PLAYER CAN CHOOSE.
// THE GUI AND THE GAME BOTH USE THIS ONE LIST, SO THE NAMES
// CAN NEVER GET OUT OF MATCH BETWEEN THE TWO CLASSES.
public enum BoardType {
    ENGLISH("English"),
    HEXAGON("Hexagon"),
    DIAMOND("Diamond");

    private final String displayName;

    BoardType(String displayName) {
        this.displayName = displayName;
    }

    // THE COMBO BOX SHOWS THIS NAME.
    @Override
    public String toString() {
        return displayName;
    }
}