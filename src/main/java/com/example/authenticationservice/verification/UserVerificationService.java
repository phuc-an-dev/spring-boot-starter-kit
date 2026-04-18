package com.example.authenticationservice.verification;

import com.example.authenticationservice.verification.dto.ConfirmVerifiedCodeRequest;
import com.example.authenticationservice.user.User;
import com.example.authenticationservice.global.enums.ErrorCode;
import com.example.authenticationservice.global.exception.ApplicationException;
import com.example.authenticationservice.global.exception.EntityNotFoundException;
import com.example.authenticationservice.user.UserRepository;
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
            throw new ApplicationException(ErrorCode.EMAIL_ALREADY_VERIFIED);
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
            throw new ApplicationException(ErrorCode.VERIFICATION_CODE_INVALID);
        }
        Date verificationExpiresAt = userVerification.getVerificationExpiresAt();
        if (verificationExpiresAt.compareTo(new Date()) < 0) {
            throw new ApplicationException(ErrorCode.VERIFICATION_CODE_EXPIRED);
        }
        user.setIsVerified(true);
        userRepository.save(user);
    }
}
