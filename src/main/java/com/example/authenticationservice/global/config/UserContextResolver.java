package com.example.authenticationservice.global.config;

import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.exception.AuthenticationException;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

public class UserContextResolver implements HandlerMethodArgumentResolver {
    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.getParameterType().equals(UserContext.class);
    }

    @Override
    public Object resolveArgument(
            MethodParameter parameter,
            ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            WebDataBinderFactory binderFactory) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
            throw new AuthenticationException(ErrorCode.UNAUTHORIZED);
        }
        String orgId = jwt.getClaimAsString("orgId");
        String roleStr = jwt.getClaimAsString("role");
        if (orgId == null || roleStr == null) {
            throw new AuthenticationException(ErrorCode.MISSING_CLAIM);
        }
        Role role = parseRole(roleStr);
        if (role == null) {
            throw new AuthenticationException(ErrorCode.MISSING_CLAIM);
        }
        return UserContext.builder()
                .userId(jwt.getSubject())
                .email(jwt.getClaimAsString("sub"))
                .orgId(orgId)
                .role(role)
                .build();
    }

    private Role parseRole(String roleStr) {
        try {
            return Role.valueOf(roleStr);
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }
}
