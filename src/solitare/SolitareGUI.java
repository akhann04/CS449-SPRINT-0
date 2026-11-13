package solitare;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

// THIS CLASS HANDLES THE WINDOW AND PLAYER CLICKS.
// IT ONLY TALKS TO THE GAME THROUGH THE SOLITAREGAME CLASS,
// SO IT DOES NOT DEPEND ON MANUALGAME OR AUTOMATEDGAME.
public class SolitareGUI extends JFrame {

    private static final long serialVersionUID = 1L;

    // TIME BETWEEN COMPUTER MOVES IN MILLISECONDS.
    private static final int COMPUTER_MOVE_DELAY = 500;

    private SolitareGame game;
    private final JPanel boardPanel;
    private final JLabel statusLabel;

    private final JComboBox<BoardType> boardTypeBox;
    private final JComboBox<Integer> boardSizeBox;
    private final JComboBox<GameMode> gameModeBox;

    private final JButton randomizeButton;
    private final JCheckBox autoRandomizeBox;
    private final JComboBox<Integer> randomizeIntervalBox;

    // THIS TIMER MAKES THE COMPUTER'S MOVES ONE AT A TIME.
    private final Timer computerTimer;

    // NEGATIVE ONE MEANS NO MARBLE IS SELECTED.
    private int selectedRow = -1;
    private int selectedCol = -1;

    // THE HOLE THE COMPUTER MOVED INTO LAST.
    private int lastMoveRow = -1;
    private int lastMoveCol = -1;

    private boolean gameOver = false;

    public SolitareGUI() {
        game = GameMode.MANUAL.createGame();

        // SET UP THE MAIN WINDOW.
        setTitle("Peg Solitare");
        setSize(760, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel(
            "Peg Solitare",
            SwingConstants.CENTER
        );

        title.setFont(new Font("Dialog", Font.BOLD, 24));

        // ADD THE BOARD TYPE OPTIONS.
        boardTypeBox = new JComboBox<>(BoardType.values());

        // ADD THE BOARD SIZE OPTIONS.
        Integer[] boardSizes = {7, 9, 11};
        boardSizeBox = new JComboBox<>(boardSizes);

        // ADD THE GAME MODE OPTIONS.
        gameModeBox = new JComboBox<>(GameMode.values());

        boardTypeBox.setSelectedItem(game.getBoardType());
        boardSizeBox.setSelectedItem(game.getBoardSize());
        gameModeBox.setSelectedItem(game.getGameMode());

        // PUT THE OPTIONS AT THE TOP OF THE WINDOW.
        JPanel settingsPanel = new JPanel();

        settingsPanel.add(new JLabel("Board type:"));
        settingsPanel.add(boardTypeBox);
        settingsPanel.add(new JLabel("Board size:"));
        settingsPanel.add(boardSizeBox);
        settingsPanel.add(new JLabel("Game mode:"));
        settingsPanel.add(gameModeBox);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(settingsPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // THIS PANEL HOLDS THE BOARD BUTTONS.
        boardPanel = new JPanel();

        boardPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        add(boardPanel, BorderLayout.CENTER);

        // SHOW THE INSTRUCTIONS AND MARBLE COUNT.
        statusLabel = new JLabel("", SwingConstants.CENTER);
        updateStatus("Select a marble.");

        JButton newGameButton = new JButton("New Game");
        newGameButton.addActionListener(event -> startNewGame());

        // THESE CONTROLS RANDOMIZE THE BOARD IN A MANUAL GAME.
        randomizeButton = new JButton("Randomize");
        randomizeButton.addActionListener(event -> randomizeBoard());

        autoRandomizeBox = new JCheckBox("Randomize every");
        autoRandomizeBox.addActionListener(
            event -> updateRandomizeInterval()
        );

        Integer[] intervals = {3, 5, 10};
        randomizeIntervalBox = new JComboBox<>(intervals);
        randomizeIntervalBox.addActionListener(
            event -> updateRandomizeInterval()
        );

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(newGameButton);
        buttonPanel.add(randomizeButton);
        buttonPanel.add(autoRandomizeBox);
        buttonPanel.add(randomizeIntervalBox);
        buttonPanel.add(new JLabel("moves"));

        JPanel controls = new JPanel(new BorderLayout(5, 5));

        controls.add(statusLabel, BorderLayout.NORTH);
        controls.add(buttonPanel, BorderLayout.SOUTH);

        add(controls, BorderLayout.SOUTH);

        computerTimer = new Timer(
            COMPUTER_MOVE_DELAY,
            event -> makeComputerMove()
        );

        updateControls();
        displayBoard();
    }

    // START A GAME USING THE SELECTED OPTIONS.
    private void startNewGame() {

        // STOP ANY COMPUTER GAME THAT IS STILL RUNNING.
        computerTimer.stop();

        int size = (Integer) boardSizeBox.getSelectedItem();
        BoardType type = (BoardType) boardTypeBox.getSelectedItem();
        GameMode mode = (GameMode) gameModeBox.getSelectedItem();

        // THE GAME MODE CREATES THE RIGHT KIND OF GAME.
        game = mode.createGame();
        game.startNewGame(size, type);

        // CLEAR THE OLD MARBLE SELECTION.
        selectedRow = -1;
        selectedCol = -1;
        lastMoveRow = -1;
        lastMoveCol = -1;

        updateRandomizeInterval();

        gameOver = game.isGameOver();

        if (game.acceptsPlayerMoves()) {
            updateStatus("Select a marble.");
        } else {
            updateStatus("The computer is playing.");
        }

        displayBoard();
        updateControls();

        if (gameOver) {
            updateStatus("Game over.");
            showGameOverMessage();
        } else if (!game.acceptsPlayerMoves()) {
            computerTimer.start();
        }
    }

    // UPDATE THE MESSAGE BELOW THE BOARD.
    private void updateStatus(String message) {
        statusLabel.setText(
            message + "  Marbles left: " + game.countPegs()
        );
    }

    // ONLY ENABLE THE RANDOMIZE CONTROLS WHEN THE GAME ALLOWS IT.
    private void updateControls() {
        boolean canRandomize = game.canRandomize() && !gameOver;

        randomizeButton.setEnabled(canRandomize);
        autoRandomizeBox.setEnabled(canRandomize);
        randomizeIntervalBox.setEnabled(canRandomize);
    }

    // DRAW THE BOARD USING THE GAME DATA.
    private void displayBoard() {
        boardPanel.removeAll();

        int size = game.getBoardSize();

        boardPanel.setLayout(
            new GridLayout(size, size, 5, 5)
        );

        // USE SMALLER MARBLES FOR BIGGER BOARDS.
        int fontSize = Math.max(18, 36 - size);

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                int cell = game.getCell(row, col);

                // LEAVE BLANK SPACES OUTSIDE THE BOARD SHAPE.
                if (cell == SolitareGame.INVALID) {
                    boardPanel.add(new JPanel());
                    continue;
                }

                // MAKE A BUTTON FOR EACH PLAYABLE HOLE.
                JButton hole = new JButton();

                hole.setFont(
                    new Font("Dialog", Font.BOLD, fontSize)
                );

                hole.setForeground(new Color(0, 120, 60));
                hole.setFocusPainted(false);
                hole.setMargin(new Insets(0, 0, 0, 0));

                // SHOW A CIRCLE WHEN A MARBLE IS PRESENT.
                if (cell == SolitareGame.PEG) {
                    hole.setText("●");
                }

                // OUTLINE THE SELECTED MARBLE IN ORANGE.
                if (row == selectedRow && col == selectedCol) {
                    hole.setBorder(
                        BorderFactory.createLineBorder(
                            Color.ORANGE, 4
                        )
                    );
                }

                // OUTLINE THE COMPUTER'S LAST MOVE IN BLUE.
                if (row == lastMoveRow && col == lastMoveCol) {
                    hole.setBorder(
                        BorderFactory.createLineBorder(
                            Color.BLUE, 4
                        )
                    );
                }

                // REMEMBER WHICH POSITION THIS BUTTON USES.
                final int clickedRow = row;
                final int clickedCol = col;

                hole.addActionListener(event ->
                    handleClick(clickedRow, clickedCol)
                );

                boardPanel.add(hole);
            }
        }

        // REFRESH THE BOARD AFTER THE BUTTONS ARE ADDED.
        boardPanel.revalidate();
        boardPanel.repaint();
    }

    // HANDLE THE POSITION THE PLAYER CLICKED.
    private void handleClick(int row, int col) {

        // STOP MOVES AFTER THE GAME ENDS OR WHEN THE COMPUTER IS PLAYING.
        if (gameOver || !game.acceptsPlayerMoves()) {
            return;
        }

        if (game.getCell(row, col) == SolitareGame.PEG) {

            // CLICK THE SAME MARBLE AGAIN TO CLEAR THE SELECTION.
            if (row == selectedRow && col == selectedCol) {
                selectedRow = -1;
                selectedCol = -1;

                updateStatus("Select a marble.");

            } else {

                // SELECT THE MARBLE THE PLAYER CLICKED.
                selectedRow = row;
                selectedCol = col;

                updateStatus("Now select an empty hole.");
            }

        } else if (selectedRow == -1) {

            // THE PLAYER NEEDS TO SELECT A MARBLE FIRST.
            updateStatus("Select a marble first.");

        } else {

            // REMEMBER THE COUNT SO WE KNOW IF THE MOVE CAUSED A RANDOMIZE.
            int randomizedBefore = game.getRandomizeCount();

            if (game.makeMove(selectedRow, selectedCol, row, col)) {

                // CLEAR THE SELECTION AFTER A VALID MOVE.
                selectedRow = -1;
                selectedCol = -1;

                // CHECK WHETHER ANY VALID MOVES REMAIN.
                gameOver = game.isGameOver();

                if (gameOver) {
                    updateStatus("Game over.");
                } else if (game.getRandomizeCount() > randomizedBefore) {
                    updateStatus(
                        "Move completed. The board was randomized!"
                    );
                } else {
                    updateStatus("Move completed. Select a marble.");
                }

                displayBoard();
                updateControls();

                if (gameOver) {
                    showGameOverMessage();
                }

                return;

            } else {

                // LET THE PLAYER KNOW THE MOVE WAS INVALID.
                updateStatus(
                    "Invalid move. Choose another empty hole."
                );
            }
        }

        displayBoard();
    }

    // RANDOMIZE THE BOARD WHEN THE BUTTON IS CLICKED.
    private void randomizeBoard() {
        if (!gameOver && game.randomizeBoard()) {

            // THE OLD SELECTION MAY NOT HAVE A MARBLE ANYMORE.
            selectedRow = -1;
            selectedCol = -1;

            updateStatus("Board randomized. Select a marble.");
            displayBoard();
        }
    }

    // TELL THE GAME HOW OFTEN TO RANDOMIZE.
    // GAMES THAT CANNOT RANDOMIZE IGNORE THIS.
    private void updateRandomizeInterval() {
        int interval = 0;

        if (autoRandomizeBox.isSelected()) {
            interval = (Integer) randomizeIntervalBox.getSelectedItem();
        }

        game.setRandomizeInterval(interval);
    }

    // THE TIMER CALLS THIS TO MAKE ONE COMPUTER MOVE.
    private void makeComputerMove() {
        Move move = game.makeAutomatedMove();

        if (move != null) {
            lastMoveRow = move.getToRow();
            lastMoveCol = move.getToCol();

            updateStatus("Computer moved from " + move + ".");
        }

        gameOver = game.isGameOver();

        displayBoard();
        updateControls();

        // STOP WHEN THE GAME IS OVER OR THE GAME DOES NOT MOVE BY ITSELF.
        if (gameOver || move == null) {
            computerTimer.stop();
        }

        if (gameOver) {
            updateStatus("Game over.");
            showGameOverMessage();
        }
    }

    // SHOW THE FINAL RESULT.
    private void showGameOverMessage() {
        int remaining = game.countPegs();
        String player = game.acceptsPlayerMoves() ? "You" : "The computer";
        String message;

        if (game.isWon()) {
            message = player + " won! Only one marble remains.";
        } else {
            message = "No more valid moves!\n"
                + "Marbles remaining: " + remaining;
        }

        JOptionPane.showMessageDialog(
            this,
            message,
            "Game Over",
            JOptionPane.INFORMATION_MESSAGE
        );
    }
}