package com.CarSales.Util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

@Component
public class CookieUtil {

    @Value("${jwt.expirationMs}")
    private long jwtExpirationMs;

    @Value("${jwt.refresh.expirationMs}")
    private long jwtRefreshExpirationMs;

    public void createCookie(HttpServletResponse response, String name, String value, long maxAgeInMs) {
        // We no longer need the Java Cookie object, as we build the header string manually.
        long maxAgeInSeconds = maxAgeInMs / 1000;

        String cookieHeader = String.format(
                "%s=%s; Max-Age=%d; Path=/; HttpOnly; Secure; SameSite=None",
                name, value, maxAgeInSeconds
        );

        // Use the standard HttpHeaders constant for the header name for safety.
        response.addHeader(HttpHeaders.SET_COOKIE, cookieHeader);
    }


    public void createAccessTokenCookie(HttpServletResponse response, String token) {
        createCookie(response, "accessToken", token, jwtExpirationMs);
    }

    public void createRefreshTokenCookie(HttpServletResponse response, String token) {
        createCookie(response, "refreshToken", token, jwtRefreshExpirationMs);
    }

    public void clearCookie(HttpServletResponse response, String name) {
        String cookieHeader = String.format(
                "%s=; Max-Age=0; Path=/; HttpOnly; Secure; SameSite=None",
                name
        );

        response.addHeader(HttpHeaders.SET_COOKIE, cookieHeader);
    }

    public static Optional<String> readCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        return Arrays.stream(cookies)
                .filter(cookie -> name.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findAny();
    }
}
