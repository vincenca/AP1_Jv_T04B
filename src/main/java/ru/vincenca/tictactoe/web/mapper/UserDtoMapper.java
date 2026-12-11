package ru.vincenca.tictactoe.web.mapper;

import ru.vincenca.tictactoe.domain.model.User;
import ru.vincenca.tictactoe.web.model.UserDto;

/*
 Маппер пользователя между domain и web.
*/

public class UserDtoMapper {
    public UserDto toDto(User user) {
        return new UserDto(user.getUuid(), user.getLogin());
    }
}
