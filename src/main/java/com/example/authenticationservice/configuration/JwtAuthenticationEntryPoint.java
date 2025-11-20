package com.example.authenticationservice.configuration;

import com.example.authenticationservice.constant.ApplicationResponseCode;
import com.example.authenticationservice.dto.response.ErrorApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        ErrorApiResponse<?> errorApiResponse = ErrorApiResponse.builder().errorCode(ApplicationResponseCode.UNAUTHORIZED).message("Unauthorized").build();
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(new ObjectMapper().writeValueAsString(errorApiResponse));
        response.flushBuffer();
    }
}
