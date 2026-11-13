package solitare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// THESE TESTS CHECK THE MANUAL GAME MODE AND RANDOMIZING.
public class ManualGameTest {

    private ManualGame game;

    // USE A SEEDED RANDOM SO EVERY TEST RUN IS THE SAME.
    @BeforeEach
    void setUp() {
        game = new ManualGame(new Random(42));
    }

    // A MANUAL GAME SHOULD SAY IT IS IN MANUAL MODE
    // AND THAT THE PLAYER MAKES THE MOVES.
    @Test
    void gameModeIsManual() {
        assertEquals(GameMode.MANUAL, game.getGameMode());
        assertTrue(game.acceptsPlayerMoves());
    }

    // CHOOSING MANUAL MODE CREATES A MANUAL GAME.
    @Test
    void manualModeCreatesManualGame() {
        SolitareGame created = GameMode.MANUAL.createGame();

        assertTrue(created instanceof ManualGame);
        assertEquals(GameMode.MANUAL, created.getGameMode());
    }

    // THE PLAYER CAN MAKE A MOVE ON EVERY BOARD TYPE.
    @Test
    void playerCanMoveOnEveryBoardType() {
        for (BoardType type : BoardType.values()) {
            game.startNewGame(7, type);

            int pegsBefore = game.countPegs();
            Move move = game.getValidMoves().get(0);

            assertTrue(game.makeMove(move), type.toString());
            assertEquals(pegsBefore - 1, game.countPegs(), type.toString());
        }
    }

    // A MANUAL GAME NEVER MOVES BY ITSELF.
    @Test
    void manualGameMakesNoComputerMoves() {
        assertNull(game.makeAutomatedMove());
        assertEquals(32, game.countPegs());
        assertEquals(0, game.getMoveCount());
    }

    // A MANUAL GAME ENDS AND REPORTS A LOSS WHEN NO MOVES ARE LEFT.
    @Test
    void manualGameEndsWithNoValidMoves() {
        playToSixMarbles();

        assertTrue(game.isGameOver());
        assertFalse(game.isWon());
        assertEquals(6, game.countPegs());

        // NO MORE MOVES ARE ACCEPTED.
        assertFalse(game.makeMove(4, 0, 4, 2));
    }

    // ENDING WITH ONE MARBLE IS A WIN.
    @Test
    void playerWinsWithOneMarbleLeft() {

        // EMPTY THE BOARD, THEN LEAVE TWO MARBLES NEXT TO EACH OTHER.
        for (int row = 0; row < game.getBoardSize(); row++) {
            for (int col = 0; col < game.getBoardSize(); col++) {
                if (game.getCell(row, col) != SolitareGame.INVALID) {
                    game.setCell(row, col, SolitareGame.EMPTY);
                }
            }
        }

        game.setCell(3, 1, SolitareGame.PEG);
        game.setCell(3, 2, SolitareGame.PEG);

        assertFalse(game.isGameOver());
        assertTrue(game.makeMove(3, 1, 3, 3));

        assertTrue(game.isGameOver());
        assertTrue(game.isWon());
        assertEquals(1, game.countPegs());
    }

    // RANDOMIZING KEEPS THE SAME NUMBER OF MARBLES.
    @Test
    void randomizeKeepsMarbleCount() {
        assertTrue(game.makeMove(1, 3, 3, 3));
        assertTrue(game.makeMove(2, 1, 2, 3));

        int pegsBefore = game.countPegs();

        assertTrue(game.canRandomize());
        assertTrue(game.randomizeBoard());
        assertEquals(pegsBefore, game.countPegs());
        assertEquals(1, game.getRandomizeCount());
    }

    // RANDOMIZING ONLY USES PLAYABLE HOLES AND KEEPS THE BOARD SHAPE.
    @Test
    void randomizeKeepsBoardShape() {
        game.startNewGame(9, BoardType.HEXAGON);

        int size = game.getBoardSize();
        boolean[][] invalidBefore = new boolean[size][size];

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                invalidBefore[row][col] =
                    game.getCell(row, col) == SolitareGame.INVALID;
            }
        }

        game.randomizeBoard();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                assertEquals(
                    invalidBefore[row][col],
                    game.getCell(row, col) == SolitareGame.INVALID
                );
            }
        }
    }

    // RANDOMIZING SHOULD ACTUALLY MOVE THE MARBLES.
    @Test
    void randomizeChangesTheBoard() {
        game.randomizeBoard();

        // THE ONLY EMPTY HOLE IS NOW VERY UNLIKELY TO BE THE CENTER.
        assertNotEquals(SolitareGame.EMPTY, game.getCell(3, 3));
    }

    // AFTER RANDOMIZING, THE GAME SHOULD STILL HAVE A VALID MOVE.
    @Test
    void randomizedBoardCanStillBePlayed() {
        for (BoardType type : BoardType.values()) {
            game.startNewGame(7, type);
            game.randomizeBoard();
            assertFalse(game.isGameOver(), type.toString());
        }
    }

    // THE BOARD CANNOT BE RANDOMIZED AFTER THE GAME IS OVER.
    @Test
    void cannotRandomizeAfterGameOver() {
        playToSixMarbles();

        assertFalse(game.canRandomize());
        assertFalse(game.randomizeBoard());
        assertEquals(0, game.getRandomizeCount());

        // THE MARBLE AT ROW 2, COLUMN 6 SHOULD NOT HAVE MOVED.
        assertEquals(SolitareGame.PEG, game.getCell(2, 6));
    }

    // WITH AN INTERVAL OF 2, THE BOARD RANDOMIZES EVERY SECOND MOVE.
    @Test
    void periodicRandomizeHappensEveryNMoves() {
        game.setRandomizeInterval(2);

        assertTrue(game.makeMove(1, 3, 3, 3));
        assertEquals(0, game.getRandomizeCount());

        assertTrue(game.makeMove(game.getValidMoves().get(0)));
        assertEquals(1, game.getRandomizeCount());

        assertTrue(game.makeMove(game.getValidMoves().get(0)));
        assertEquals(1, game.getRandomizeCount());

        assertTrue(game.makeMove(game.getValidMoves().get(0)));
        assertEquals(2, game.getRandomizeCount());

        // FOUR MOVES REMOVE FOUR MARBLES EVEN WITH RANDOMIZING.
        assertEquals(28, game.countPegs());
    }

    // AN INTERVAL OF ZERO TURNS PERIODIC RANDOMIZING OFF.
    @Test
    void noPeriodicRandomizeByDefault() {
        assertEquals(0, game.getRandomizeInterval());

        assertTrue(game.makeMove(1, 3, 3, 3));
        assertTrue(game.makeMove(2, 1, 2, 3));

        assertEquals(0, game.getRandomizeCount());
    }

    // A NEGATIVE INTERVAL IS NOT ALLOWED.
    @Test
    void negativeIntervalIsRejected() {
        assertThrows(
            IllegalArgumentException.class,
            () -> game.setRandomizeInterval(-1)
        );
    }

    // PLAY THE SAME 26 MOVES AS SOLITAREGAMETEST,
    // WHICH END WITH SIX MARBLES AND NO VALID JUMPS.
    private void playToSixMarbles() {
        int[][] moves = {
            {1, 3, 3, 3}, {2, 1, 2, 3}, {0, 2, 2, 2}, {0, 4, 0, 2},
            {2, 3, 2, 1}, {2, 0, 2, 2}, {2, 4, 0, 4}, {2, 6, 2, 4},
            {3, 1, 1, 3}, {0, 4, 2, 2}, {3, 2, 1, 2}, {0, 2, 2, 2},
            {3, 4, 1, 4}, {3, 6, 3, 4}, {3, 3, 3, 5}, {4, 0, 2, 0},
            {4, 2, 4, 0}, {4, 4, 4, 2}, {4, 5, 2, 5}, {1, 4, 3, 6},
            {4, 6, 2, 6}, {5, 2, 3, 2}, {2, 2, 4, 2}, {5, 3, 3, 1},
            {2, 0, 4, 2}, {6, 3, 4, 5}
        };

        for (int[] move : moves) {
            assertTrue(game.makeMove(move[0], move[1], move[2], move[3]));
        }
    }
}