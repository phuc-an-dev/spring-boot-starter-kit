package com.example.authenticationservice.global.constant;

public interface ApplicationRegex {
    String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[.?!@&])[a-zA-Z\\d.?!@&]{8,32}$";
}
