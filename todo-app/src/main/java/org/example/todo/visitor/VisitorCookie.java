package org.example.todo.visitor;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.time.Duration;
import java.util.UUID;

/**
 * Gibt jedem Browser eine zufällige Kennung, damit jeder Besucher seine eigene Liste hat.
 * Das ist keine Anmeldung: Wer das Cookie löscht, beginnt mit einer leeren Liste.
 */
@Component
public class VisitorCookie {

    public static final String NAME = "visitor";
    private static final Duration MAX_AGE = Duration.ofDays(30);

    private final HttpServletRequest request;
    private final HttpServletResponse response;

    public VisitorCookie(HttpServletRequest request, HttpServletResponse response) {
        this.request = request;
        this.response = response;
    }

    /** Liefert die Kennung des aktuellen Besuchers und legt beim ersten Aufruf eine neue an. */
    public String currentVisitor() {
        Cookie cookie = WebUtils.getCookie(request, NAME);
        if (cookie != null && isUuid(cookie.getValue())) {
            return cookie.getValue();
        }
        String visitor = UUID.randomUUID().toString();
        response.addHeader(HttpHeaders.SET_COOKIE, ResponseCookie.from(NAME, visitor)
                .httpOnly(true)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(MAX_AGE)
                .build()
                .toString());
        return visitor;
    }

    private static boolean isUuid(String value) {
        try {
            return UUID.fromString(value).toString().equals(value);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
