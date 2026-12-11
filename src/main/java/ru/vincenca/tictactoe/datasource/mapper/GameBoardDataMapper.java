package ru.vincenca.tictactoe.datasource.mapper;

import ru.vincenca.tictactoe.datasource.model.GameBoardData;
import ru.vincenca.tictactoe.domain.model.GameBoard;

/*
 Маппер игрового поля между domain и datasource.
*/

public class GameBoardDataMapper {
    public GameBoardData toData(GameBoard board) {
        return new GameBoardData(board.getCells());
    }

    public GameBoard toDomain(GameBoardData data) {
        return new GameBoard(data.getCells());
    }
}
