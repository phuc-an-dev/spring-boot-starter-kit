package com.example.authenticationservice.testdata.constant;

public final class TestConstants {
    // Email Constants
    public static final String VALID_EMAIL = "test@example.com";
    public static final String NON_EXISTENT_EMAIL = "notexist@example.com";

    // Password Constants
    public static final String VALID_PASSWORD = "TestPassword123!@";
    public static final String INVALID_PASSWORD = "WrongPassword123!@";
    public static final String ENCODED_PASSWORD = "encoded-password";

    // Token Constants
    public static final String ACCESS_TOKEN = "access-token";
    public static final String REFRESH_TOKEN = "refresh-token";

    // User Constants
    public static final String USER_ID = "user-123";
    public static final String ORG_ID = "org-456";
    public static final String OTHER_ORG_ID = "org-789";
    public static final String EMPLOYEE_EMAIL = "employee@example.com";

    // Error Messages
    public static final String EMAIL_ALREADY_EXISTS_MSG = "Email already existed";
    public static final String USER_NOT_FOUND_MSG = "User not found with email: ";
    public static final String ACCOUNT_NOT_VERIFIED_MSG = "Account is not verified";
    public static final String PASSWORD_INCORRECT_MSG = "Password incorrect";
}
