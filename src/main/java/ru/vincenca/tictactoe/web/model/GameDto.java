package ru.vincenca.tictactoe.web.model;

import ru.vincenca.tictactoe.domain.model.GameStatus;
import java.util.UUID;

public class GameDto {
    private UUID id;
    private GameBoardDto board;
    private GameStatus status;

    /* UUID игрока, играющего X. */
    private UUID playerXUuid;

    /* UUID игрока, играющего O. */
    private UUID playerOUuid;

    /* UUID игрока, чей сейчас ход. */
    private UUID currentPlayerUuid;

    /* UUID победителя (если есть). */
    private UUID winnerUuid;

    /* true, если игра против компьютера. */
    private boolean againstComputer;

    public GameDto() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public GameBoardDto getBoard() {
        return board;
    }

    public void setBoard(GameBoardDto board) {
        this.board = board;
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = status;
    }

    public UUID getPlayerXUuid() {
        return playerXUuid;
    }

    public void setPlayerXUuid(UUID playerXUuid) {
        this.playerXUuid = playerXUuid;
    }

    public UUID getPlayerOUuid() {
        return playerOUuid;
    }

    public void setPlayerOUuid(UUID playerOUuid) {
        this.playerOUuid = playerOUuid;
    }

    public UUID getCurrentPlayerUuid() {
        return currentPlayerUuid;
    }

    public void setCurrentPlayerUuid(UUID currentPlayerUuid) {
        this.currentPlayerUuid = currentPlayerUuid;
    }

    public UUID getWinnerUuid() {
        return winnerUuid;
    }

    public void setWinnerUuid(UUID winnerUuid) {
        this.winnerUuid = winnerUuid;
    }

    public boolean isAgainstComputer() {
        return againstComputer;
    }

    public void setAgainstComputer(boolean againstComputer) {
        this.againstComputer = againstComputer;
    }
}
