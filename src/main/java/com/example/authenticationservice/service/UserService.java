package com.example.authenticationservice.service;

import com.example.authenticationservice.dto.request.UserRequest;
import com.example.authenticationservice.dto.response.UserResponse;
import com.example.authenticationservice.entity.User;
import com.example.authenticationservice.enums.Role;
import com.example.authenticationservice.exception.ApplicationValidationException;
import com.example.authenticationservice.exception.EntityNotFoundException;
import com.example.authenticationservice.mapper.UserMapper;
import com.example.authenticationservice.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserService {
    UserRepository userRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;

    @PreAuthorize("hasAuthority('user:create')")
    public UserResponse create(UserRequest userRequest) {
        User user = userMapper.toUser(userRequest);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(Role.USER);
        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new ApplicationValidationException("User already exists");
        }
        return userMapper.toUserResponse(user);
    }

    @PreAuthorize("hasAuthority('user:self:read')")
    public UserResponse getMyInfo() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email).orElseThrow(() -> new EntityNotFoundException("User not found"));
        UserResponse userResponse = userMapper.toUserResponse(user);
        userResponse.setPermissionSet(user.getRole().getPermissions());
        return userResponse;
    }

    @PreAuthorize("hasAuthority('user:delete')")
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    @PreAuthorize("hasAuthority('user:filter')")
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(userMapper::toUserResponse).toList();
    }

    @PreAuthorize("hasAuthority('user:read')")
    public UserResponse getUser(String id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toUserResponse(user);
    }
}
