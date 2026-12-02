package solitare;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// THIS CLASS IS A GAME PLAYED BY A PERSON.
// THE PLAYER CHOOSES EACH MOVE, AND THE BOARD CAN BE RANDOMIZED.
public class ManualGame extends SolitareGame {

    // HOW MANY SHUFFLES TO TRY WHEN LOOKING FOR A BOARD THAT CAN STILL MOVE.
    private static final int MAX_SHUFFLE_TRIES = 100;

    private final Random random;

    // RANDOMIZE AFTER THIS MANY MOVES. ZERO MEANS NEVER.
    private int randomizeInterval = 0;

    // HOW MANY TIMES THE BOARD HAS BEEN RANDOMIZED.
    private int randomizeCount = 0;

    public ManualGame() {
        this(new Random());
    }

    // TESTS PASS IN A SEEDED RANDOM SO THE RESULTS ARE REPEATABLE.
    public ManualGame(Random random) {
        super();
        this.random = random;
    }

    @Override
    public GameMode getGameMode() {
        return GameMode.MANUAL;
    }

    // THE PLAYER MAKES THE MOVES BY CLICKING.
    @Override
    public boolean acceptsPlayerMoves() {
        return true;
    }

    // MAKE THE PLAYER'S MOVE, THEN RANDOMIZE IF IT IS TIME TO.
    @Override
    public boolean makeMove(int fromRow, int fromCol,
                            int toRow, int toCol) {

        boolean moved = super.makeMove(fromRow, fromCol, toRow, toCol);

        // CHECK WHETHER THIS MOVE REACHED THE RANDOMIZE INTERVAL.
        if (moved
                && randomizeInterval > 0
                && getMoveCount() % randomizeInterval == 0
                && !isGameOver()) {
            randomizeBoard();
        }

        return moved;
    }

    // A MANUAL GAME CAN BE RANDOMIZED UNTIL IT IS OVER.
    @Override
    public boolean canRandomize() {
        return !isGameOver();
    }

    // MOVE THE MARBLES TO RANDOM HOLES.
    // THE NUMBER OF MARBLES STAYS THE SAME, AND WE TRY TO
    // LEAVE AT LEAST ONE VALID MOVE SO THE GAME CAN CONTINUE.
    @Override
    public boolean randomizeBoard() {

        // DO NOT RANDOMIZE A GAME THAT IS ALREADY OVER.
        if (!canRandomize()) {
            return false;
        }

        // FIND EVERY PLAYABLE HOLE.
        List<int[]> holes = new ArrayList<>();

        for (int row = 0; row < getBoardSize(); row++) {
            for (int col = 0; col < getBoardSize(); col++) {
                if (getCell(row, col) != INVALID) {
                    holes.add(new int[] {row, col});
                }
            }
        }

        int pegs = countPegs();

        for (int tries = 0; tries < MAX_SHUFFLE_TRIES; tries++) {

            // SHUFFLE THE HOLES AND PUT A MARBLE IN THE FIRST ONES.
            Collections.shuffle(holes, random);

            for (int index = 0; index < holes.size(); index++) {
                int[] hole = holes.get(index);
                setCell(hole[0], hole[1], index < pegs ? PEG : EMPTY);
            }

            // STOP WHEN THE NEW BOARD STILL HAS A VALID MOVE.
            if (!isGameOver()) {
                break;
            }
        }

        randomizeCount++;

        // SAVE THE SHUFFLED BOARD SO REPLAY SHOWS THE SAME LAYOUT.
        recordBoard();

        return true;
    }

    // SET HOW OFTEN TO RANDOMIZE. ZERO TURNS IT OFF.
    @Override
    public void setRandomizeInterval(int interval) {
        if (interval < 0) {
            throw new IllegalArgumentException(
                "The interval cannot be negative."
            );
        }
        randomizeInterval = interval;
    }

    public int getRandomizeInterval() {
        return randomizeInterval;
    }

    @Override
    public int getRandomizeCount() {
        return randomizeCount;
    }
}
