package ru.vincenca.tictactoe.datasource.model;

import ru.vincenca.tictactoe.domain.model.GameStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "games")
public class GameData {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Embedded
    private GameBoardData board;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private GameStatus status;

    @Column(name = "player_x_uuid")
    private UUID playerXUuid;

    @Column(name = "player_o_uuid")
    private UUID playerOUuid;

    @Column(name = "current_player_uuid")
    private UUID currentPlayerUuid;

    @Column(name = "winner_uuid")
    private UUID winnerUuid;

    @Column(name = "against_computer", nullable = false)
    private boolean againstComputer;

    public GameData() {

    }

    public GameData(UUID id,
                    GameBoardData board,
                    GameStatus status,
                    UUID playerXUuid,
                    UUID playerOUuid,
                    UUID currentPlayerUuid,
                    UUID winnerUuid,
                    boolean againstComputer) {
        this.id = id;
        this.board = board;
        this.status = status;
        this.playerXUuid = playerXUuid;
        this.playerOUuid = playerOUuid;
        this.currentPlayerUuid = currentPlayerUuid;
        this.winnerUuid = winnerUuid;
        this.againstComputer = againstComputer;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public GameBoardData getBoard() {
        return board;
    }

    public void setBoard(GameBoardData board) {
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
