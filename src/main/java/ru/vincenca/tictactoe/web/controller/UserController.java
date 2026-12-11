package ru.vincenca.tictactoe.web.controller;

import ru.vincenca.tictactoe.domain.model.User;
import ru.vincenca.tictactoe.domain.service.UserService;
import ru.vincenca.tictactoe.web.mapper.UserDtoMapper;
import ru.vincenca.tictactoe.web.model.UserDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

/*
 Контроллер пользователей.

   GET /user/{uuid} — получить информацию о пользователе по UUID.
*/

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final UserDtoMapper userDtoMapper;

    public UserController(UserService userService, UserDtoMapper userDtoMapper) {
        this.userService = userService;
        this.userDtoMapper = userDtoMapper;
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<UserDto> getUser(@PathVariable("uuid") UUID uuid) {
        User user = userService.getById(uuid);
        return ResponseEntity.ok(userDtoMapper.toDto(user));
    }
}
