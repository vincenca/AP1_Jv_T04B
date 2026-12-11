package ru.vincenca.tictactoe.di;

import ru.vincenca.tictactoe.datasource.mapper.GameBoardDataMapper;
import ru.vincenca.tictactoe.datasource.mapper.GameDataMapper;
import ru.vincenca.tictactoe.datasource.mapper.UserDataMapper;
import ru.vincenca.tictactoe.datasource.repository.GameRepository;
import ru.vincenca.tictactoe.datasource.repository.UserRepository;
import ru.vincenca.tictactoe.domain.service.AuthService;
import ru.vincenca.tictactoe.domain.service.GameService;
import ru.vincenca.tictactoe.domain.service.MinimaxGameService;
import ru.vincenca.tictactoe.domain.service.UserService;
import ru.vincenca.tictactoe.web.auth.AuthFilter;
import ru.vincenca.tictactoe.web.mapper.GameBoardDtoMapper;
import ru.vincenca.tictactoe.web.mapper.GameDtoMapper;
import ru.vincenca.tictactoe.web.mapper.UserDtoMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public GameBoardDataMapper gameBoardDataMapper() {
        return new GameBoardDataMapper();
    }

    @Bean
    public GameDataMapper gameDataMapper(GameBoardDataMapper gameBoardDataMapper) {
        return new GameDataMapper(gameBoardDataMapper);
    }

    @Bean
    public UserDataMapper userDataMapper() {
        return new UserDataMapper();
    }

    @Bean
    public UserService userService(UserRepository userRepository, UserDataMapper userDataMapper) {
        return new UserService(userRepository, userDataMapper);
    }

    @Bean
    public AuthService authService(UserService userService) {
        return new AuthService(userService);
    }

    @Bean
    public GameService gameService(GameRepository gameRepository,
                                   GameDataMapper gameDataMapper) {
        return new MinimaxGameService(gameRepository, gameDataMapper);
    }

    @Bean
    public GameBoardDtoMapper gameBoardDtoMapper() {
        return new GameBoardDtoMapper();
    }

    @Bean
    public GameDtoMapper gameDtoMapper(GameBoardDtoMapper gameBoardDtoMapper) {
        return new GameDtoMapper(gameBoardDtoMapper);
    }

    @Bean
    public UserDtoMapper userDtoMapper() {
        return new UserDtoMapper();
    }

    @Bean
    public AuthFilter authFilter(AuthService authService) {
        return new AuthFilter(authService);
    }
}
