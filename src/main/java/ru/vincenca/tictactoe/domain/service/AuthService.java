package ru.vincenca.tictactoe.domain.service;

import ru.vincenca.tictactoe.domain.exception.UnauthorizedException;
import ru.vincenca.tictactoe.domain.model.User;
import ru.vincenca.tictactoe.web.model.SignUpRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private final UserService userService;

    public AuthService(UserService userService) {
        this.userService = userService;
    }

    public boolean signUp(SignUpRequest request) {
        if (request == null) {
            return false;
        }

        String login = request.getLogin();
        String password = request.getPassword();

        if (login == null || login.isBlank() || password == null || password.isBlank()) {
            return false;
        }

        if (userService.existsByLogin(login)) {
            return false;
        }

        userService.register(login, password);

        return true;
    }

    public UUID signIn(String base64Credentials) {
        if (base64Credentials == null || base64Credentials.isBlank()) {
            throw new UnauthorizedException("Missing Authorization header");
        }

        Credentials creds = decode(base64Credentials);

        if (creds == null) {
            throw new UnauthorizedException("Malformed Authorization header");
        }

        Optional<User> userOpt = userService.findByLogin(creds.login);

        if (userOpt.isEmpty()) {
            throw new UnauthorizedException("Invalid login or password");
        }

        User user = userOpt.get();

        if (!user.getPassword().equals(creds.password)) {
            throw new UnauthorizedException("Invalid login or password");
        }

        return user.getUuid();
    }

    private static Credentials decode(String base64Credentials) {
        try {
            byte[] decoded = Base64.getDecoder().decode(base64Credentials.trim());

            String pair = new String(decoded, StandardCharsets.UTF_8);

            int idx = pair.indexOf(':');

            if (idx <= 0 || idx == pair.length() - 1) {
                return null;
            }

            return new Credentials(pair.substring(0, idx), pair.substring(idx + 1));

        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static final class Credentials {
        final String login;
        final String password;

        Credentials(String login, String password) {
            this.login = login;
            this.password = password;
        }
    }
}
