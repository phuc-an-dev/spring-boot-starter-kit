package com.example.authenticationservice.verification;

import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.user.User;
import com.example.authenticationservice.user.UserRepository;
import com.example.authenticationservice.verification.dto.ConfirmVerifiedCodeRequest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserVerificationService {
    private static final int VERIFICATION_CODE_EXPIRY_MINUTES = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    UserVerificationRepository userVerificationRepository;
    UserRepository userRepository;
    MailService mailService;

    public void resendVerificationCode(String email) {
        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "User not found with this email: " + email));
        if (user.getIsVerified()) {
            throw new ApplicationException(ErrorCode.EMAIL_ALREADY_VERIFIED);
        }
        this.sendVerifiedCode(email);
    }

    public void sendVerifiedCode(String email) {
        UserVerification userVerification =
                userVerificationRepository
                        .findById(email)
                        .orElseGet(() -> UserVerification.builder().email(email).build());
        String code = generateVerificationCode();
        Instant now = Instant.now();
        userVerification.setVerifiedCode(code);
        userVerification.setVerificationSentAt(now);
        userVerification.setVerificationExpiresAt(
                now.plus(VERIFICATION_CODE_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        userVerificationRepository.save(userVerification);
        mailService.sendVerifyCode(email, code);
    }

    public String generateVerificationCode() {
        return String.valueOf(100000 + SECURE_RANDOM.nextInt(900000));
    }

    public void confirmVerifiedCode(ConfirmVerifiedCodeRequest confirmVerifiedCodeRequest) {
        String email = confirmVerifiedCodeRequest.getEmail();
        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "User not found with this email: " + email));
        UserVerification userVerification =
                userVerificationRepository
                        .findById(email)
                        .orElseThrow(
                                () ->
                                        new EntityNotFoundException(
                                                "User verification not found with this email: "
                                                        + email));
        String code = confirmVerifiedCodeRequest.getCode();
        if (!code.equals(userVerification.getVerifiedCode())) {
            throw new ApplicationException(ErrorCode.VERIFICATION_CODE_INVALID);
        }
        if (userVerification.getVerificationExpiresAt().isBefore(Instant.now())) {
            throw new ApplicationException(ErrorCode.VERIFICATION_CODE_EXPIRED);
        }
        user.setIsVerified(true);
        userRepository.save(user);
    }
}
