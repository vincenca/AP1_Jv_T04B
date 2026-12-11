package ru.vincenca.tictactoe.datasource.mapper;

import ru.vincenca.tictactoe.datasource.model.UserData;
import ru.vincenca.tictactoe.domain.model.User;

/*
 Маппер пользователя между domain и datasource.
*/

public class UserDataMapper {
    public UserData toData(User user) {
        return new UserData(user.getUuid(), user.getLogin(), user.getPassword());
    }

    public User toDomain(UserData data) {
        return new User(data.getUuid(), data.getLogin(), data.getPassword());
    }
}
