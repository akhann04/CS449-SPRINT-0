package solitare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// THESE TESTS CHECK THE AUTOMATED GAME MODE.
public class AutomatedGameTest {

    private AutomatedGame game;

    // USE A SEEDED RANDOM SO EVERY TEST RUN IS THE SAME.
    @BeforeEach
    void setUp() {
        game = new AutomatedGame(new Random(7));
    }

    // AN AUTOMATED GAME SHOULD SAY IT IS IN AUTOMATED MODE
    // AND THAT THE PLAYER DOES NOT MAKE THE MOVES.
    @Test
    void gameModeIsAutomated() {
        assertEquals(GameMode.AUTOMATED, game.getGameMode());
        assertFalse(game.acceptsPlayerMoves());
    }

    // CHOOSING AUTOMATED MODE CREATES AN AUTOMATED GAME.
    @Test
    void automatedModeCreatesAutomatedGame() {
        SolitareGame created = GameMode.AUTOMATED.createGame();

        assertTrue(created instanceof AutomatedGame);
        assertEquals(GameMode.AUTOMATED, created.getGameMode());
    }

    // THE COMPUTER'S FIRST MOVE SHOULD BE A VALID JUMP.
    @Test
    void computerMakesValidMove() {
        Move move = game.makeAutomatedMove();

        assertNotNull(move);

        // THE START AND JUMPED HOLES ARE EMPTY, THE END HAS A MARBLE.
        assertEquals(SolitareGame.EMPTY,
            game.getCell(move.getFromRow(), move.getFromCol()));
        assertEquals(SolitareGame.EMPTY,
            game.getCell(move.getMiddleRow(), move.getMiddleCol()));
        assertEquals(SolitareGame.PEG,
            game.getCell(move.getToRow(), move.getToCol()));

        // ON A NEW ENGLISH BOARD EVERY MOVE LANDS IN THE CENTER.
        assertEquals(3, move.getToRow());
        assertEquals(3, move.getToCol());

        assertEquals(31, game.countPegs());
        assertEquals(1, game.getMoveCount());
    }

    // EACH COMPUTER MOVE REMOVES EXACTLY ONE MARBLE.
    @Test
    void eachComputerMoveRemovesOneMarble() {
        for (int move = 1; move <= 10; move++) {
            assertNotNull(game.makeAutomatedMove());
            assertEquals(32 - move, game.countPegs());
        }
    }

    // THE COMPUTER PLAYS UNTIL THE GAME IS OVER ON EVERY BOARD.
    @Test
    void computerPlaysEveryBoardUntilGameOver() {
        int[] sizes = {7, 9, 11};

        for (BoardType type : BoardType.values()) {
            for (int size : sizes) {
                game.startNewGame(size, type);

                String description = type + ", size " + size;
                int startPegs = game.countPegs();

                int moves = game.playToEnd();

                assertTrue(game.isGameOver(), description);
                assertEquals(moves, game.getMoveCount(), description);

                // EVERY MOVE REMOVED ONE MARBLE.
                assertEquals(
                    startPegs - moves, game.countPegs(), description
                );
            }
        }
    }

    // NO MORE MOVES ARE MADE ONCE THE GAME IS OVER.
    @Test
    void noComputerMovesAfterGameOver() {
        game.playToEnd();

        int pegs = game.countPegs();

        assertNull(game.makeAutomatedMove());
        assertEquals(pegs, game.countPegs());
    }

    // AN AUTOMATED GAME CANNOT BE RANDOMIZED.
    @Test
    void automatedGameCannotRandomize() {
        assertFalse(game.canRandomize());
        assertFalse(game.randomizeBoard());

        // SETTING AN INTERVAL IS IGNORED.
        game.setRandomizeInterval(2);
        game.makeAutomatedMove();
        game.makeAutomatedMove();

        assertEquals(0, game.getRandomizeCount());
    }

    // A NEW AUTOMATED GAME IS NOT ALREADY OVER.
    @Test
    void newAutomatedGameIsNotOver() {
        game.startNewGame(11, BoardType.DIAMOND);

        assertFalse(game.isGameOver());
        assertEquals(0, game.getMoveCount());
    }
}