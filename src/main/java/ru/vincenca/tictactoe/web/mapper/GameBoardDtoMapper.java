package ru.vincenca.tictactoe.web.mapper;

import ru.vincenca.tictactoe.domain.model.GameBoard;
import ru.vincenca.tictactoe.web.model.GameBoardDto;
import java.util.ArrayList;
import java.util.List;

/*
 Маппер игрового поля между domain и web.
*/

public class GameBoardDtoMapper {

    public GameBoardDto toDto(GameBoard board) {
        int[][] cells = board.getCells();
        List<List<Integer>> dto = new ArrayList<>(GameBoard.SIZE);

        for (int i = 0; i < GameBoard.SIZE; i++) {
            List<Integer> row = new ArrayList<>(GameBoard.SIZE);

            for (int j = 0; j < GameBoard.SIZE; j++) {
                row.add(cells[i][j]);
            }

            dto.add(row);
        }

        return new GameBoardDto(dto);
    }

    public GameBoard toDomain(GameBoardDto dto) {
        List<List<Integer>> cells = dto.getCells();

        if (cells == null) {
            throw new IllegalArgumentException("Board cells must not be null");
        }

        int[][] arr = new int[GameBoard.SIZE][GameBoard.SIZE];

        for (int i = 0; i < GameBoard.SIZE; i++) {
            List<Integer> row = cells.get(i);

            if (row == null || row.size() != GameBoard.SIZE) {
                throw new IllegalArgumentException(
                    "Each row must have " + GameBoard.SIZE + " cells");
            }

            for (int j = 0; j < GameBoard.SIZE; j++) {
                arr[i][j] = row.get(j);
            }
        }

        return new GameBoard(arr);
    }
}
