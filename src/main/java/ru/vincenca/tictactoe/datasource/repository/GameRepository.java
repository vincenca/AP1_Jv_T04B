package ru.vincenca.tictactoe.datasource.repository;

import ru.vincenca.tictactoe.datasource.model.GameData;
import ru.vincenca.tictactoe.domain.model.GameStatus;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface GameRepository extends CrudRepository<GameData, UUID> {
    List<GameData> findAllByStatus(GameStatus status);
}
