package ru.vincenca.tictactoe.web.controller;

import ru.vincenca.tictactoe.domain.service.AuthService;
import ru.vincenca.tictactoe.web.model.SignUpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, Boolean>> signUp(@RequestBody SignUpRequest request) {
        if (request == null || request.getLogin() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("registered", false));
        }

        boolean ok = authService.signUp(request);

        if (!ok) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("registered", false));
        }

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(Map.of("registered", true));
    }

    @PostMapping("/signin")
    public ResponseEntity<Map<String, UUID>> signIn(
        @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        String base64 = extractBase64(authorizationHeader);
        UUID userUuid = authService.signIn(base64);
        return ResponseEntity.ok(Map.of("uuid", userUuid));
    }

    private static String extractBase64(String header) {
        if (header == null || !header.startsWith("Basic ")) {
            return header;
        }

        return header.substring("Basic ".length()).trim();
    }
}
