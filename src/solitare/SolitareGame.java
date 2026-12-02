package solitare;

import java.util.ArrayList;
import java.util.List;

// THIS CLASS HANDLES THE BOARD AND THE GAME RULES.
// IT HOLDS EVERYTHING THAT MANUAL AND AUTOMATED GAMES HAVE IN COMMON.
// MANUALGAME AND AUTOMATEDGAME EXTEND THIS CLASS.
public abstract class SolitareGame {

    // THESE NUMBERS TELL US WHAT EACH BOARD POSITION CONTAINS.
    public static final int INVALID = -1;
    public static final int EMPTY = 0;
    public static final int PEG = 1;

    // HORIZONTAL, VERTICAL, AND DIAGONAL JUMPS.
    private static final int[][] DIRECTIONS = {
        {-2, 0},
        {2, 0},
        {0, -2},
        {0, 2},
        {-2, -2},
        {-2, 2},
        {2, -2},
        {2, 2}
    };

    private int[][] board;

    // START WITH A SIZE 7 ENGLISH BOARD.
    private int boardSize = 7;
    private BoardType boardType = BoardType.ENGLISH;

    // HOW MANY VALID MOVES HAVE BEEN MADE IN THIS GAME.
    private int moveCount = 0;

    public SolitareGame() {
        startNewGame();
    }

    // EACH KIND OF GAME SAYS WHICH MODE IT IS.
    public abstract GameMode getGameMode();

    // TRUE IF A PERSON MAKES THE MOVES BY CLICKING THE BOARD.
    public abstract boolean acceptsPlayerMoves();

    // RESET THE GAME USING THE CURRENT BOARD SIZE AND TYPE.
    public void startNewGame() {
        startNewGame(boardSize, boardType);
    }

    // CREATE A NEW BOARD USING THE PLAYER'S CHOICES.
    public void startNewGame(int size, BoardType type) {

        // ONLY ALLOW THE SIZES USED IN THIS GAME.
        if (size != 7 && size != 9 && size != 11) {
            throw new IllegalArgumentException(
                "Board size must be 7, 9, or 11."
            );
        }

        // A BOARD TYPE MUST BE CHOSEN.
        if (type == null) {
            throw new IllegalArgumentException(
                "Choose English, Hexagon, or Diamond."
            );
        }

        boardSize = size;
        boardType = type;
        board = new int[size][size];
        moveCount = 0;

        int center = size / 2;

        // CHECK EACH POSITION TO BUILD THE CHOSEN BOARD SHAPE.
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                boolean playable;

                if (type == BoardType.ENGLISH) {

                    // THE MIDDLE THREE ROWS AND COLUMNS MAKE A CROSS.
                    playable =
                        Math.abs(row - center) <= 1
                        || Math.abs(col - center) <= 1;

                } else if (type == BoardType.DIAMOND) {

                    // KEEP POSITIONS CLOSE ENOUGH TO THE CENTER.
                    playable =
                        Math.abs(row - center)
                        + Math.abs(col - center) <= center;

                } else {

                    // USE DISTANCES FROM THE CENTER TO MAKE A HEXAGON.
                    int q = col - center;
                    int r = row - center;

                    playable =
                        Math.abs(q) <= center
                        && Math.abs(r) <= center
                        && Math.abs(q + r) <= center;
                }

                // FILL PLAYABLE POSITIONS WITH MARBLES.
                board[row][col] = playable ? PEG : INVALID;
            }
        }

        // THE CENTER HOLE ALWAYS STARTS EMPTY.
        board[center][center] = EMPTY;
    }

    // RETURN WHAT IS STORED AT THIS POSITION.
    public int getCell(int row, int col) {
        return board[row][col];
    }

    // LET SUBCLASSES CHANGE A PLAYABLE POSITION (USED TO RANDOMIZE).
    protected void setCell(int row, int col, int value) {
        if (board[row][col] == INVALID || value == INVALID) {
            throw new IllegalArgumentException(
                "Only playable holes can be changed."
            );
        }
        board[row][col] = value;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public BoardType getBoardType() {
        return boardType;
    }

    public int getMoveCount() {
        return moveCount;
    }

    // CHECK THAT THE POSITION IS INSIDE THE ARRAY.
    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < boardSize
            && col >= 0 && col < boardSize;
    }

    // CHECK THE MOVE BEFORE CHANGING THE BOARD.
    public boolean isValidMove(int fromRow, int fromCol,
                               int toRow, int toCol) {

        // BOTH POSITIONS MUST BE INSIDE THE ARRAY.
        if (!isInsideBoard(fromRow, fromCol)
                || !isInsideBoard(toRow, toCol)) {
            return false;
        }

        // START ON A MARBLE AND LAND IN AN EMPTY HOLE.
        if (board[fromRow][fromCol] != PEG
                || board[toRow][toCol] != EMPTY) {
            return false;
        }

        int rowDistance = Math.abs(toRow - fromRow);
        int colDistance = Math.abs(toCol - fromCol);

        // A JUMP MUST GO TWO POSITIONS IN AN ALLOWED DIRECTION.
        boolean horizontal =
            rowDistance == 0 && colDistance == 2;

        boolean vertical =
            rowDistance == 2 && colDistance == 0;

        boolean diagonal =
            rowDistance == 2 && colDistance == 2;

        if (!(horizontal || vertical || diagonal)) {
            return false;
        }

        // FIND THE POSITION BETWEEN THE START AND END.
        int middleRow = (fromRow + toRow) / 2;
        int middleCol = (fromCol + toCol) / 2;

        // THERE MUST BE A MARBLE TO JUMP OVER.
        return board[middleRow][middleCol] == PEG;
    }

    // COMPLETE THE MOVE IF IT IS VALID.
    // BOTH GAME MODES MAKE THEIR MOVES THROUGH THIS METHOD.
    public boolean makeMove(int fromRow, int fromCol,
                            int toRow, int toCol) {

        if (!isValidMove(fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        int middleRow = (fromRow + toRow) / 2;
        int middleCol = (fromCol + toCol) / 2;

        // EMPTY THE START AND REMOVE THE JUMPED MARBLE.
        board[fromRow][fromCol] = EMPTY;
        board[middleRow][middleCol] = EMPTY;

        // PUT THE MOVING MARBLE IN THE DESTINATION.
        board[toRow][toCol] = PEG;

        moveCount++;

     // SAVE THE BOARD AFTER A SUCCESSFUL MOVE.
        recordBoard();
        return true;
    }

    // SAME AS ABOVE, USING A MOVE OBJECT.
    public boolean makeMove(Move move) {
        return makeMove(
            move.getFromRow(), move.getFromCol(),
            move.getToRow(), move.getToCol()
        );
    }

    // COUNT HOW MANY MARBLES ARE STILL ON THE BOARD.
    public int countPegs() {
        int count = 0;

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                if (board[row][col] == PEG) {
                    count++;
                }
            }
        }

        return count;
    }

    // LIST EVERY VALID MOVE ON THE BOARD.
    public List<Move> getValidMoves() {
        List<Move> moves = new ArrayList<>();

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {

                // ONLY CHECK POSITIONS THAT HAVE A MARBLE.
                if (board[row][col] != PEG) {
                    continue;
                }

                for (int[] direction : DIRECTIONS) {
                    int toRow = row + direction[0];
                    int toCol = col + direction[1];

                    if (isValidMove(row, col, toRow, toCol)) {
                        moves.add(new Move(row, col, toRow, toCol));
                    }
                }
            }
        }

        return moves;
    }

    // THE GAME IS OVER WHEN NO VALID MOVES ARE LEFT.
    public boolean isGameOver() {
        return getValidMoves().isEmpty();
    }

    // THE PLAYER WINS IF ONLY ONE MARBLE IS LEFT AT THE END.
    public boolean isWon() {
        return isGameOver() && countPegs() == 1;
    }

    // ---- THINGS ONLY SOME GAME MODES CAN DO ----
    // THE GUI CAN CALL THESE ON ANY GAME. EACH SUBCLASS OVERRIDES
    // THE ONES THAT APPLY TO IT, SO THE GUI NEVER HAS TO CHECK
    // WHICH SUBCLASS IT HAS.

    // CAN THE BOARD BE RANDOMIZED RIGHT NOW? NOT BY DEFAULT.
    public boolean canRandomize() {
        return false;
    }

    // RANDOMIZE THE BOARD. RETURNS FALSE IF THIS GAME CANNOT.
    public boolean randomizeBoard() {
        return false;
    }

    // RANDOMIZE EVERY N MOVES. IGNORED BY GAMES THAT CANNOT RANDOMIZE.
    public void setRandomizeInterval(int interval) {
        // NOTHING TO DO BY DEFAULT.
    }

    // HOW MANY TIMES THE BOARD HAS BEEN RANDOMIZED.
    public int getRandomizeCount() {
        return 0;
    }

    // MAKE ONE COMPUTER MOVE. RETURNS THE MOVE, OR NULL IF
    // THIS GAME DOES NOT MOVE BY ITSELF OR IS ALREADY OVER.
    public Move makeAutomatedMove() {
        return null;
    }
    
    
    
 // MANUAL AND AUTOMATED GAMES USE THE SAME RECORDING CODE.
    private final GameRecording recording = new GameRecording();

    public void startRecording(java.nio.file.Path file) throws java.io.IOException {
        recording.start(file, this);
    }

    // SAVE THE BOARD AFTER A MOVE OR A RANDOMIZE.
    protected void recordBoard() {
        try {
            recording.saveBoard(this);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException("Could not save the game.", e);
        }
    }

    public void stopRecording() throws java.io.IOException {
        recording.close();
    }

    // SHOW A SAVED BOARD DURING REPLAY.
    public void showReplayBoard(int[][] savedBoard) {
        for (int row = 0; row < getBoardSize(); row++) {
            for (int col = 0; col < getBoardSize(); col++) {
                setCell(row, col, savedBoard[row][col]);
            }
        }
    }
}
