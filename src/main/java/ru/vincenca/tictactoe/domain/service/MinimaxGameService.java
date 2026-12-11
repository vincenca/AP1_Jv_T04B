package ru.vincenca.tictactoe.domain.service;

import ru.vincenca.tictactoe.datasource.mapper.GameDataMapper;
import ru.vincenca.tictactoe.datasource.model.GameData;
import ru.vincenca.tictactoe.datasource.repository.GameRepository;
import ru.vincenca.tictactoe.domain.exception.GameNotFoundException;
import ru.vincenca.tictactoe.domain.exception.InvalidGameStateException;
import ru.vincenca.tictactoe.domain.model.Game;
import ru.vincenca.tictactoe.domain.model.GameBoard;
import ru.vincenca.tictactoe.domain.model.GameStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MinimaxGameService implements GameService {

    private final GameRepository repository;
    private final GameDataMapper dataMapper;

    public MinimaxGameService(GameRepository repository, GameDataMapper dataMapper) {
        this.repository = repository;
        this.dataMapper = dataMapper;
    }

    @Override
    public Game createGame(UUID creatorUuid, boolean againstComputer) {
        if (creatorUuid == null) {
            throw new InvalidGameStateException("Creator uuid must not be null");
        }

        UUID id = UUID.randomUUID();

        GameStatus status = againstComputer ? GameStatus.TURN_OF_PLAYER : GameStatus.WAITING_FOR_PLAYERS;

        UUID currentPlayer = againstComputer ? creatorUuid : null;

        Game game = new Game(
            id,
            new GameBoard(),
            status,
            creatorUuid,
            null,
            currentPlayer,
            null,
            againstComputer
        );

        repository.save(dataMapper.toData(game));

        return game;
    }

    @Override
    public Game joinGame(UUID gameId, UUID playerUuid) {
        if (playerUuid == null) {
            throw new InvalidGameStateException("Player uuid must not be null");
        }

        Game game = getGame(gameId);

        if (game.getStatus() != GameStatus.WAITING_FOR_PLAYERS) {
            throw new InvalidGameStateException(
                "Game is not waiting for players: " + game.getStatus());
        }

        if (game.getPlayerXUuid().equals(playerUuid)) {
            throw new InvalidGameStateException(
                "Creator cannot join their own game as the second player");
        }

        Game joined = withStatus(game, GameStatus.TURN_OF_PLAYER, game.getPlayerXUuid(), null)
            .withPlayerO(playerUuid);

        repository.save(dataMapper.toData(joined));

        return joined;
    }

    @Override
    public Game getGame(UUID gameId) {
        return repository.findById(gameId)
            .map(dataMapper::toDomain)
            .orElseThrow(() -> new GameNotFoundException("Game with id " + gameId + " not found"));
    }

    @Override
    public List<Game> getAvailableGames() {
        List<GameData> data = repository
            .findAllByStatus(GameStatus.WAITING_FOR_PLAYERS);

        List<Game> result = new ArrayList<>(data.size());

        for (GameData gd : data) {
            result.add(dataMapper.toDomain(gd));
        }

        return result;
    }

    @Override
    public Game makeMove(Game newState, UUID playerUuid) {
        if (newState == null) {
            throw new InvalidGameStateException("Game must not be null");
        }

        Game previous = getGame(newState.getId());

        validateMove(previous, newState, playerUuid);

        int winningSymbol = findWinningSymbol(newState.getBoard());

        if (winningSymbol == GameBoard.X) {
            return finalizeWin(newState, previous.getPlayerXUuid());
        }

        if (winningSymbol == GameBoard.O) {
            return finalizeWin(newState, previous.getPlayerOUuid());
        }

        if (isFull(newState.getBoard())) {
            return finalizeDraw(newState);
        }

        if (previous.isAgainstComputer()) {
            Game afterComputer = getComputerMove(newState);

            int winAfterComp = findWinningSymbol(afterComputer.getBoard());

            if (winAfterComp == GameBoard.O) {
                return finalizeWin(afterComputer, previous.getPlayerOUuid());
            }

            if (isFull(afterComputer.getBoard())) {
                return finalizeDraw(afterComputer);
            }

            return persist(afterComputer);
        }

        UUID nextPlayer = previous.getOpponentUuid(playerUuid);
        Game updated = withStatus(newState, GameStatus.TURN_OF_PLAYER, nextPlayer, null);

        return persist(updated);
    }

    public Game getComputerMove(Game game) {
        int[][] cells = copyOf(game.getBoard().getCells());
        int[] bestMove = findBestMove(cells);

        if (bestMove == null) {
            return game;
        }

        GameBoard board = new GameBoard(cells);

        board.setCell(bestMove[0], bestMove[1], GameBoard.O);

        return withStatus(new Game(game.getId(), board, game.getStatus(),
                game.getPlayerXUuid(), game.getPlayerOUuid(),
                game.getCurrentPlayerUuid(), game.getWinnerUuid(),
                game.isAgainstComputer()),
            GameStatus.TURN_OF_PLAYER, game.getPlayerXUuid(), null);
    }

    private void validateMove(Game previous, Game newState, UUID playerUuid) {
        if (previous.getStatus() != GameStatus.TURN_OF_PLAYER) {
            throw new InvalidGameStateException(
                "Game is not active: " + previous.getStatus());
        }

        if (playerUuid == null || !previous.getCurrentPlayerUuid().equals(playerUuid)) {
            throw new InvalidGameStateException("It is not your turn");
        }

        int expectedSymbol = playerUuid.equals(previous.getPlayerXUuid())
            ? GameBoard.X
            : GameBoard.O;

        int[][] prev = previous.getBoard().getCells();
        int[][] curr = newState.getBoard().getCells();
        int diffs = 0;
        int newRow = -1;
        int newCol = -1;
        int newValue = GameBoard.EMPTY;

        for (int i = 0; i < GameBoard.SIZE; i++) {
            for (int j = 0; j < GameBoard.SIZE; j++) {
                if (prev[i][j] != curr[i][j]) {
                    diffs++;

                    if (prev[i][j] == GameBoard.EMPTY) {
                        newRow = i;
                        newCol = j;
                        newValue = curr[i][j];
                    }
                }
            }
        }

        if (diffs != 1) {
            throw new InvalidGameStateException(
                "Expected exactly one cell change, got " + diffs);
        }

        if (newValue != expectedSymbol) {
            throw new InvalidGameStateException(
                "New cell value must be " + expectedSymbol + " for current player, got "
                    + newValue + " at [" + newRow + "," + newCol + "]");
        }
    }

    private int findWinningSymbol(GameBoard board) {
        int[][] c = board.getCells();

        for (int i = 0; i < GameBoard.SIZE; i++) {
            if (c[i][0] != GameBoard.EMPTY && c[i][0] == c[i][1] && c[i][1] == c[i][2]) {
                return c[i][0];
            }
        }

        for (int j = 0; j < GameBoard.SIZE; j++) {
            if (c[0][j] != GameBoard.EMPTY && c[0][j] == c[1][j] && c[1][j] == c[2][j]) {
                return c[0][j];
            }
        }

        if (c[0][0] != GameBoard.EMPTY && c[0][0] == c[1][1] && c[1][1] == c[2][2]) {
            return c[0][0];
        }

        if (c[0][2] != GameBoard.EMPTY && c[0][2] == c[1][1] && c[1][1] == c[2][0]) {
            return c[0][2];
        }

        return GameBoard.EMPTY;
    }

    private boolean isFull(GameBoard board) {
        int[][] c = board.getCells();

        for (int i = 0; i < GameBoard.SIZE; i++) {
            for (int j = 0; j < GameBoard.SIZE; j++) {
                if (c[i][j] == GameBoard.EMPTY) {
                    return false;
                }
            }
        }

        return true;
    }

    private Game finalizeWin(Game game, UUID winnerUuid) {
        Game result = withStatus(game, GameStatus.WIN_OF_PLAYER, null, winnerUuid);

        return persist(result);
    }

    private Game finalizeDraw(Game game) {
        Game result = withStatus(game, GameStatus.DRAW, null, null);

        return persist(result);
    }

    private Game persist(Game game) {
        repository.save(dataMapper.toData(game));

        return game;
    }

    private Game withStatus(Game game, GameStatus status, UUID currentPlayerUuid, UUID winnerUuid) {
        return new Game(
            game.getId(),
            game.getBoard(),
            status,
            game.getPlayerXUuid(),
            game.getPlayerOUuid(),
            currentPlayerUuid,
            winnerUuid,
            game.isAgainstComputer()
        );
    }

    private int[] findBestMove(int[][] board) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        for (int i = 0; i < GameBoard.SIZE; i++) {
            for (int j = 0; j < GameBoard.SIZE; j++) {
                if (board[i][j] == GameBoard.EMPTY) {
                    board[i][j] = GameBoard.O;
                    int score = minimax(board, 0, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
                    board[i][j] = GameBoard.EMPTY;

                    if (score > bestScore) {
                        bestScore = score;
                        bestMove = new int[]{i, j};
                    }
                }
            }
        }

        return bestMove;
    }

    private int minimax(int[][] board, int depth, boolean isMaximizing, int alpha, int beta) {
        int score = evaluate(board);

        if (score == 10) return score - depth;

        if (score == -10) return score + depth;

        if (isFull(new GameBoard(board))) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;

            for (int i = 0; i < GameBoard.SIZE; i++) {
                for (int j = 0; j < GameBoard.SIZE; j++) {
                    if (board[i][j] == GameBoard.EMPTY) {
                        board[i][j] = GameBoard.O;
                        int value = minimax(board, depth + 1, false, alpha, beta);
                        board[i][j] = GameBoard.EMPTY;
                        best = Math.max(best, value);
                        alpha = Math.max(alpha, best);
                        if (beta <= alpha) {
                            return best;
                        }
                    }
                }
            }

            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < GameBoard.SIZE; i++) {
                for (int j = 0; j < GameBoard.SIZE; j++) {
                    if (board[i][j] == GameBoard.EMPTY) {
                        board[i][j] = GameBoard.X;
                        int value = minimax(board, depth + 1, true, alpha, beta);
                        board[i][j] = GameBoard.EMPTY;
                        best = Math.min(best, value);
                        beta = Math.min(beta, best);
                        if (beta <= alpha) {
                            return best;
                        }
                    }
                }
            }

            return best;
        }
    }

    private int evaluate(int[][] board) {
        for (int i = 0; i < GameBoard.SIZE; i++) {
            if (board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                if (board[i][0] == GameBoard.O) return 10;
                if (board[i][0] == GameBoard.X) return -10;
            }
        }

        for (int j = 0; j < GameBoard.SIZE; j++) {
            if (board[0][j] == board[1][j] && board[1][j] == board[2][j]) {
                if (board[0][j] == GameBoard.O) return 10;
                if (board[0][j] == GameBoard.X) return -10;
            }
        }

        if (board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            if (board[0][0] == GameBoard.O) return 10;
            if (board[0][0] == GameBoard.X) return -10;
        }

        if (board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            if (board[0][2] == GameBoard.O) return 10;
            if (board[0][2] == GameBoard.X) return -10;
        }

        return 0;
    }

    private static int[][] copyOf(int[][] src) {
        int[][] copy = new int[src.length][];

        for (int i = 0; i < src.length; i++) {
            copy[i] = java.util.Arrays.copyOf(src[i], src[i].length);
        }

        return copy;
    }
}
