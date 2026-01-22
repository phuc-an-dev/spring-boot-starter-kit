package com.example.authenticationservice.configuration;

import com.example.authenticationservice.properties.GoogleProperties;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

@Configuration
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GoogleAuthConfig {
    GoogleProperties googleProperties;

    @Bean
    public GoogleIdTokenVerifier getGoogleIdTokenVerifier() {
        String googleClientId = googleProperties.getClientId();
        return new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance()).setAudience(Collections.singleton(googleClientId)).build();
    }
}
