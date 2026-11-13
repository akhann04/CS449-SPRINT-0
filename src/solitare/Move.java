package solitare;

// ONE JUMP FROM A STARTING HOLE TO AN ENDING HOLE.
// OTHER CLASSES USE THE GETTERS INSTEAD OF REMEMBERING
// WHICH ARRAY POSITION MEANS WHAT.
public final class Move {

    private final int fromRow;
    private final int fromCol;
    private final int toRow;
    private final int toCol;

    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
    }

    public int getFromRow() {
        return fromRow;
    }

    public int getFromCol() {
        return fromCol;
    }

    public int getToRow() {
        return toRow;
    }

    public int getToCol() {
        return toCol;
    }

    // THE POSITION OF THE MARBLE THAT IS JUMPED OVER.
    public int getMiddleRow() {
        return (fromRow + toRow) / 2;
    }

    public int getMiddleCol() {
        return (fromCol + toCol) / 2;
    }

    // FOR EXAMPLE "(3, 1) to (3, 3)".
    @Override
    public String toString() {
        return "(" + fromRow + ", " + fromCol + ") to ("
            + toRow + ", " + toCol + ")";
    }
}