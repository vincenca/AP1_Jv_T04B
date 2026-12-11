package ru.vincenca.tictactoe.web.mapper;

import ru.vincenca.tictactoe.domain.model.Game;
import ru.vincenca.tictactoe.web.model.GameDto;

/*
 Маппер текущей игры между domain и web.
*/

public class GameDtoMapper {

    private final GameBoardDtoMapper boardMapper;

    public GameDtoMapper(GameBoardDtoMapper boardMapper) {
        this.boardMapper = boardMapper;
    }

    public GameDto toDto(Game game) {
        GameDto dto = new GameDto();

        dto.setId(game.getId());
        dto.setBoard(boardMapper.toDto(game.getBoard()));
        dto.setStatus(game.getStatus());
        dto.setPlayerXUuid(game.getPlayerXUuid());
        dto.setPlayerOUuid(game.getPlayerOUuid());
        dto.setCurrentPlayerUuid(game.getCurrentPlayerUuid());
        dto.setWinnerUuid(game.getWinnerUuid());
        dto.setAgainstComputer(game.isAgainstComputer());

        return dto;
    }

    public Game toDomain(GameDto dto) {
        return new Game(
            dto.getId(),
            boardMapper.toDomain(dto.getBoard()),
            dto.getStatus(),
            dto.getPlayerXUuid(),
            dto.getPlayerOUuid(),
            dto.getCurrentPlayerUuid(),
            dto.getWinnerUuid(),
            dto.isAgainstComputer()
        );
    }
}
