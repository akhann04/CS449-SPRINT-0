package solitare;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

// THIS CLASS SAVES THE BOARD AND LOADS IT FOR REPLAY.
public class GameRecording implements AutoCloseable {

    private BufferedWriter writer;

    // OPEN THE FILE AND SAVE THE BOARD BEFORE THE FIRST MOVE.
    public void start(Path file, SolitareGame game) throws IOException {
        close();
        writer = Files.newBufferedWriter(file);

        try {
            saveBoard(game);
        } catch (IOException e) {
            try {
                close();
            } catch (IOException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    // SAVE THE CURRENT BOARD ON ONE LINE.
    public void saveBoard(SolitareGame game) throws IOException {
        if (writer == null) {
            return;
        }

        // COMMAS SEPARATE THE CELLS, AND SEMICOLONS SEPARATE THE ROWS.
        StringJoiner rows = new StringJoiner(";");
        int size = game.getBoardSize();

        for (int row = 0; row < size; row++) {
            StringJoiner cells = new StringJoiner(",");

            for (int col = 0; col < size; col++) {
                cells.add(Integer.toString(game.getCell(row, col)));
            }

            rows.add(cells.toString());
        }

        writer.write(rows.toString());
        writer.newLine();
        writer.flush();
    }

    // READ THE BOARDS IN THE ORDER THEY WERE SAVED.
    public static List<int[][]> load(Path file) throws IOException {
        List<int[][]> boards = new ArrayList<>();

        for (String line : Files.readAllLines(file)) {
            String[] rows = line.split(";", -1);
            int size = rows.length;

            if (!boards.isEmpty() && size != boards.get(0).length) {
                throw new IOException("The board size changes in this recording.");
            }

            int[][] board = new int[size][size];

            // TURN EACH SAVED ROW BACK INTO BOARD CELLS.
            for (int row = 0; row < size; row++) {
                String[] cells = rows[row].split(",", -1);

                if (cells.length != size) {
                    throw new IOException("The saved board has an invalid size.");
                }

                for (int col = 0; col < size; col++) {
                    try {
                        board[row][col] = Integer.parseInt(cells[col]);
                    } catch (NumberFormatException e) {
                        throw new IOException("The saved board has an invalid cell.", e);
                    }
                }
            }

            boards.add(board);
        }

        if (boards.isEmpty()) {
            throw new IOException("The recording is empty.");
        }

        return boards;
    }

    // CLOSE THE FILE WHEN RECORDING IS DONE.
    @Override
    public void close() throws IOException {
        if (writer != null) {
            BufferedWriter currentWriter = writer;
            writer = null;
            currentWriter.close();
        }
    }
}
