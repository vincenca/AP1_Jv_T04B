package ru.vincenca.tictactoe.domain.service;

import ru.vincenca.tictactoe.domain.model.Game;
import java.util.List;
import java.util.UUID;

public interface GameService {

    Game createGame(UUID creatorUuid, boolean againstComputer);

    Game joinGame(UUID gameId, UUID playerUuid);

    Game getGame(UUID gameId);

    List<Game> getAvailableGames();

    Game makeMove(Game newState, UUID playerUuid);
}
