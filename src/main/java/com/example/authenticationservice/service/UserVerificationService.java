package com.example.authenticationservice.service;

import com.example.authenticationservice.constant.ApplicationResponseCode;
import com.example.authenticationservice.dto.request.ConfirmVerifiedCodeRequest;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.entity.UserVerification;
import com.example.authenticationservice.exception.ApplicationException;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.repository.UserRepository;
import com.example.authenticationservice.repository.UserVerificationRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserVerificationService {
    private static final int FIVE_MINUTES_IN_MS = 5 * 60 * 1000;
    UserVerificationRepository userVerificationRepository;
    UserRepository userRepository;
    MailService mailService;

    public void resendVerificationCode(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found with this email: " + email));
        if (user.getIsVerified()) {
            throw new ApplicationException("This email already verified", ApplicationResponseCode.EMAIL_ALREADY_VERIFIED);
        }
        this.sendVerifiedCode(email);
    }

    public void sendVerifiedCode(String email) {
        UserVerification userVerification = userVerificationRepository.findById(email).orElseGet(() -> UserVerification.builder().email(email).build());
        String code = generateVerificationCode();
        userVerification.setVerifiedCode(code);
        userVerification.setVerificationSentAt(new Date());
        userVerification.setVerificationExpiresAt(new Date(System.currentTimeMillis() + FIVE_MINUTES_IN_MS));
        userVerificationRepository.save(userVerification);
        mailService.sendVerifyCode(email, code);
    }

    public String generateVerificationCode() {
        return String.valueOf(100000 + (int) (Math.random() * 900000));
    }

    public void confirmVerifiedCode(ConfirmVerifiedCodeRequest confirmVerifiedCodeRequest) {
        String email = confirmVerifiedCodeRequest.getEmail();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found with this email: " + email));
        UserVerification userVerification = userVerificationRepository.findById(email).orElseThrow(() -> new EntityNotFoundException("User verification not found with this email: " + email));
        String code = confirmVerifiedCodeRequest.getCode();
        if (!code.equals(userVerification.getVerifiedCode())) {
            throw new ApplicationException("Verification code is invalid", ApplicationResponseCode.VERIFICATION_CODE_INVALID);
        }
        Date verificationExpiresAt = userVerification.getVerificationExpiresAt();
        if (verificationExpiresAt.compareTo(new Date()) < 0) {
            throw new ApplicationException("Verification code is expired", ApplicationResponseCode.VERIFICATION_CODE_EXPIRED);
        }
        user.setIsVerified(true);
        userRepository.save(user);
    }
}
