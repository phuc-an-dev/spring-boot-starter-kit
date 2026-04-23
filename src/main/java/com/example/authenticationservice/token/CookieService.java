package com.example.authenticationservice.token;

import com.example.authenticationservice.global.properties.AppProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CookieService {
    public static final String ACCESS_TOKEN = "access_token";
    public static final String REFRESH_TOKEN = "refresh_token";
    AppProperties appProperties;
    HttpServletRequest request;
    HttpServletResponse response;

    public void addCookie(String name, String value, int maxAge) {
        ResponseCookie cookie =
                ResponseCookie.from(name, value != null ? value : "")
                        .maxAge(maxAge)
                        .path("/")
                        .httpOnly(true)
                        .secure(true)
                        .sameSite("Strict")
                        .domain(appProperties.getCookieDomain())
                        .build();
        response.addHeader("Set-Cookie", cookie.toString());
    }

    public void removeCookie(String name) {
        addCookie(name, null, 0);
    }

    public String getCookie(String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }

    public void clearCookie() {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                removeCookie(cookie.getName());
            }
        }
    }

    public void addAuthenticationCookie(String accessToken, String refreshToken) {
        int accessTokenExpiresIn = appProperties.getAccessTokenExpiresIn();
        int refreshTokenExpiresIn = appProperties.getRefreshTokenExpiresIn();
        addCookie(ACCESS_TOKEN, accessToken, accessTokenExpiresIn);
        addCookie(REFRESH_TOKEN, refreshToken, refreshTokenExpiresIn);
    }

    public void removeAuthenticationCookie() {
        removeCookie(ACCESS_TOKEN);
        removeCookie(REFRESH_TOKEN);
    }
}
