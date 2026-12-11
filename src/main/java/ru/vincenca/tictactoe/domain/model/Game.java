package ru.vincenca.tictactoe.domain.model;

import java.util.Objects;
import java.util.UUID;

/*
 Текущая игра: идентификатор (UUID), игровое поле, статус и
 информация об игроках/значках.
*/

public class Game {
    private final UUID id;
    private final GameBoard board;
    private final GameStatus status;

    /* UUID игрока, играющего крестиками (X). */
    private final UUID playerXUuid;

    /* UUID игрока, играющего ноликами (O). null, если ожидаем второго игрока. */
    private final UUID playerOUuid;

    /* UUID игрока, чей сейчас ход. null, если статус не TURN_OF_PLAYER. */
    private final UUID currentPlayerUuid;

    /* UUID победителя. null, если статус не WIN_OF_PLAYER. */
    private final UUID winnerUuid;

    /* true, если второй игрок — компьютер. */
    private final boolean againstComputer;

    public Game(UUID id,
                GameBoard board,
                GameStatus status,
                UUID playerXUuid,
                UUID playerOUuid,
                UUID currentPlayerUuid,
                UUID winnerUuid,
                boolean againstComputer) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.board = Objects.requireNonNull(board, "board must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.playerXUuid = playerXUuid;
        this.playerOUuid = playerOUuid;
        this.currentPlayerUuid = currentPlayerUuid;
        this.winnerUuid = winnerUuid;
        this.againstComputer = againstComputer;
    }

    public UUID getId() {
        return id;
    }

    public GameBoard getBoard() {
        return board;
    }

    public GameStatus getStatus() {
        return status;
    }

    public UUID getPlayerXUuid() {
        return playerXUuid;
    }

    public UUID getPlayerOUuid() {
        return playerOUuid;
    }

    public UUID getCurrentPlayerUuid() {
        return currentPlayerUuid;
    }

    public UUID getWinnerUuid() {
        return winnerUuid;
    }

    public boolean isAgainstComputer() {
        return againstComputer;
    }

    /* Возвращает копию игры с подставленным UUID второго игрока (O). */
    public Game withPlayerO(UUID playerOUuid) {
        return new Game(id, board, status, playerXUuid, playerOUuid,
            currentPlayerUuid, winnerUuid, againstComputer);
    }

    /* Возвращает UUID соперника по UUID текущего игрока. */
    public UUID getOpponentUuid(UUID playerUuid) {
        if (playerUuid == null) {
            return null;
        }

        if (playerUuid.equals(playerXUuid)) {
            return playerOUuid;
        }

        if (playerUuid.equals(playerOUuid)) {
            return playerXUuid;
        }

        return null;
    }
}
