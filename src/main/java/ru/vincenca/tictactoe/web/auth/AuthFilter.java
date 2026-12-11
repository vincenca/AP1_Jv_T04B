package ru.vincenca.tictactoe.web.auth;

import ru.vincenca.tictactoe.domain.exception.UnauthorizedException;
import ru.vincenca.tictactoe.domain.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

public class AuthFilter extends GenericFilterBean {
    public static final String AUTH_USER_UUID_ATTRIBUTE = "auth.user.uuid";
    private static final String BASIC_PREFIX = "Basic ";

    private static final Set<String> BYPASS_PATH_PREFIXES = Set.of(
            "/auth",
            "/error",
            "/favicon.ico"
    );

    private final AuthService authService;

    public AuthFilter(AuthService authService) {
        this.authService = authService;
    }


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestUri = httpRequest.getRequestURI();

        String servletPath = httpRequest.getServletPath();

        boolean isBypassed = matchesAnyBypassPrefix(requestUri)

                || matchesAnyBypassPrefix(servletPath);


        if (isBypassed) {
            chain.doFilter(request, response);

            return;

        }

        String header = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);

        if (header == null || !header.startsWith(BASIC_PREFIX)) {
            unauthorized(httpResponse, "Missing or malformed Authorization header");

            return;
        }

        String base64 = header.substring(BASIC_PREFIX.length()).trim();

        try {
            UUID userUuid = authService.signIn(base64);
            httpRequest.setAttribute(AUTH_USER_UUID_ATTRIBUTE, userUuid);

            Authentication auth = new UsernamePasswordAuthenticationToken(
                    userUuid, null, Collections.emptyList());

            SecurityContextHolder.getContext().setAuthentication(auth);

        } catch (UnauthorizedException ex) {
            unauthorized(httpResponse, ex.getMessage());

            return;

        }

        chain.doFilter(request, response);
    }


    private static boolean matchesAnyBypassPrefix(String path) {
        if (path == null) {
            return false;

        }

        for (String prefix : BYPASS_PATH_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }

        return false;
    }


    private static void unauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        response.setContentType("application/json");

        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String safe = message == null ? "" : message.replace("\"", "\\\"");

        response.getWriter().write("{\"error\":\"" + safe + "\"}");
    }
}
