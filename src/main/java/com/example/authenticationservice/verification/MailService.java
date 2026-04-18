package com.example.authenticationservice.verification;

import com.example.authenticationservice.global.properties.MailProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MailService {
    MailProperties mailProperties;
    MailSender mailSender;

    public void sendVerifyCode(String email, String code) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailProperties.getUsername());
        message.setTo(email);
        message.setSubject("Verify Code");
        message.setText(code);
        mailSender.send(message);
    }
}
