package ru.vincenca.tictactoe.domain.model;

import java.util.Objects;
import java.util.UUID;

/*
 Пользователь системы авторизации.
*/

public class User {

    private final UUID uuid;
    private final String login;
    private final String password;

    public User(UUID uuid, String login, String password) {
        this.uuid = Objects.requireNonNull(uuid, "uuid must not be null");
        this.login = Objects.requireNonNull(login, "login must not be null");
        this.password = Objects.requireNonNull(password, "password must not be null");
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }
}
