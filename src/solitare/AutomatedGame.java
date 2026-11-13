package solitare;

import java.util.List;
import java.util.Random;

// THIS CLASS IS A GAME PLAYED BY THE COMPUTER.
// EACH TURN THE COMPUTER PICKS ONE OF THE VALID MOVES.
public class AutomatedGame extends SolitareGame {

    private final Random random;

    public AutomatedGame() {
        this(new Random());
    }

    // TESTS PASS IN A SEEDED RANDOM SO THE RESULTS ARE REPEATABLE.
    public AutomatedGame(Random random) {
        super();
        this.random = random;
    }

    @Override
    public GameMode getGameMode() {
        return GameMode.AUTOMATED;
    }

    // THE COMPUTER MAKES THE MOVES, NOT THE PLAYER.
    @Override
    public boolean acceptsPlayerMoves() {
        return false;
    }

    // MAKE ONE COMPUTER MOVE.
    // RETURNS THE MOVE, OR NULL IF THE GAME IS ALREADY OVER.
    @Override
    public Move makeAutomatedMove() {
        List<Move> moves = getValidMoves();

        if (moves.isEmpty()) {
            return null;
        }

        Move move = chooseMove(moves);
        makeMove(move);

        return move;
    }

    // KEEP MOVING UNTIL NO VALID MOVES ARE LEFT.
    // RETURNS HOW MANY MOVES WERE MADE.
    public int playToEnd() {
        int moves = 0;

        while (makeAutomatedMove() != null) {
            moves++;
        }

        return moves;
    }

    // PICK A RANDOM MOVE FROM THE LIST.
    // A SMARTER STRATEGY CAN OVERRIDE ONLY THIS METHOD.
    protected Move chooseMove(List<Move> moves) {
        return moves.get(random.nextInt(moves.size()));
    }
}