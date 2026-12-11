package ru.vincenca.tictactoe.web.controller;

import ru.vincenca.tictactoe.domain.exception.InvalidGameStateException;
import ru.vincenca.tictactoe.domain.model.Game;
import ru.vincenca.tictactoe.domain.service.GameService;
import ru.vincenca.tictactoe.web.auth.AuthFilter;
import ru.vincenca.tictactoe.web.mapper.GameDtoMapper;
import ru.vincenca.tictactoe.web.model.GameDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.UUID;

/*
 Контроллер для игры «Крестики-Нолики».

   POST  /game/new?vsComputer=true|false   — создать новую игру
   GET   /game/available                   — список игр, ожидающих второго игрока
   POST  /game/{id}/join                   — присоединиться к игре
   GET   /game/{id}                        — получить текущее состояние игры
   PUT   /game/{id}                        — сделать ход
*/

@RestController
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;
    private final GameDtoMapper gameDtoMapper;

    public GameController(GameService gameService, GameDtoMapper gameDtoMapper) {
        this.gameService = gameService;
        this.gameDtoMapper = gameDtoMapper;
    }

    @PostMapping("/new")
    public ResponseEntity<GameDto> createGame(@RequestParam(name = "vsComputer", defaultValue = "false") boolean vsComputer,
                                              HttpServletRequest request) {
        UUID currentUser = currentUser(request);
        Game game = gameService.createGame(currentUser, vsComputer);
        return ResponseEntity.status(HttpStatus.CREATED).body(gameDtoMapper.toDto(game));
    }

    @GetMapping("/available")
    public ResponseEntity<List<GameDto>> getAvailableGames() {
        List<Game> games = gameService.getAvailableGames();
        List<GameDto> result = games.stream().map(gameDtoMapper::toDto).toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<GameDto> joinGame(@PathVariable("id") UUID id,
                                            HttpServletRequest request) {
        UUID currentUser = currentUser(request);
        Game game = gameService.joinGame(id, currentUser);
        return ResponseEntity.ok(gameDtoMapper.toDto(game));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GameDto> getGame(@PathVariable("id") UUID id) {
        Game game = gameService.getGame(id);
        return ResponseEntity.ok(gameDtoMapper.toDto(game));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GameDto> makeMove(@PathVariable("id") UUID id,
                                            @RequestBody GameDto gameDto,
                                            HttpServletRequest request) {
        if (gameDto == null) {
            throw new InvalidGameStateException("Request body must not be empty");
        }
        if (gameDto.getId() == null || !id.equals(gameDto.getId())) {
            throw new InvalidGameStateException(
                "Path id and body id do not match: path=" + id + ", body=" + gameDto.getId());
        }
        UUID currentUser = currentUser(request);
        Game domain = gameDtoMapper.toDomain(gameDto);
        Game updated = gameService.makeMove(domain, currentUser);
        return ResponseEntity.ok(gameDtoMapper.toDto(updated));
    }

    private static UUID currentUser(HttpServletRequest request) {
        Object attr = request.getAttribute(AuthFilter.AUTH_USER_UUID_ATTRIBUTE);
        if (!(attr instanceof UUID uuid)) {
            throw new InvalidGameStateException("Authenticated user is not resolved");
        }
        return uuid;
    }
}
