package ru.vincenca.tictactoe.datasource.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class GameBoardData {

    @Column(name = "board_cells", length = 64, nullable = false)
    private String cells;

    public GameBoardData() {
        this.cells = encode(new int[3][3]);
    }

    public GameBoardData(int[][] cells) {
        if (cells == null || cells.length != 3) {
            throw new IllegalArgumentException("cells must be 3x3");
        }
        this.cells = encode(cells);
    }

    public GameBoardData(String encoded) {
        this.cells = encoded == null ? encode(new int[3][3]) : encoded;
    }

    public String getEncodedCells() {
        return cells;
    }

    public void setEncodedCells(String cells) {
        this.cells = cells;
    }

    public int[][] getCells() {
        return decode(cells);
    }

    private static String encode(int[][] src) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                sb.append(src[i][j]);
                if (j < 2) sb.append(',');
            }

            if (i < 2) sb.append(';');
        }

        return sb.toString();
    }

    private static int[][] decode(String encoded) {
        int[][] result = new int[3][3];

        if (encoded == null || encoded.isEmpty()) {
            return result;
        }

        String[] rows = encoded.split(";");

        for (int i = 0; i < 3 && i < rows.length; i++) {
            String[] cols = rows[i].split(",");
            for (int j = 0; j < 3 && j < cols.length; j++) {
                result[i][j] = Integer.parseInt(cols[j].trim());
            }
        }

        return result;
    }

    public static GameBoardData empty() {
        return new GameBoardData(new int[3][3]);
    }
}
