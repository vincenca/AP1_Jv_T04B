package ru.vincenca.tictactoe.web.model;

import java.util.UUID;

public class UserDto {
    private UUID uuid;
    private String login;

    public UserDto() {
    }

    public UserDto(UUID uuid, String login) {
        this.uuid = uuid;
        this.login = login;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }
}
