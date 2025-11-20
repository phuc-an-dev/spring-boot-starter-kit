package com.example.authenticationservice.configuration;

import com.example.authenticationservice.service.CookieService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CookieBearerTokenResolver implements BearerTokenResolver {
    CookieService cookieService;

    @Override
    public String resolve(HttpServletRequest request) {
        String token = cookieService.getCookie(CookieService.ACCESS_TOKEN);
        if (StringUtils.hasText(token)) {
            return token;
        }
        String authorization = request.getHeader("Authorization");
        if (StringUtils.hasText(authorization) && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }
}
