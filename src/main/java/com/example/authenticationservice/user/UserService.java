package com.example.authenticationservice.user;

import com.example.authenticationservice.global.response.PageResponse;
import com.example.authenticationservice.user.dto.UserRequest;
import com.example.authenticationservice.user.dto.UserResponse;
import com.example.authenticationservice.global.enums.Role;
import com.example.authenticationservice.global.exception.ApplicationValidationException;
import com.example.authenticationservice.global.exception.EntityNotFoundException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        user.setIsDeleted(true);
        userRepository.save(user);
    }

    @PreAuthorize("hasAuthority('user:filter')")
    public PageResponse<UserResponse> getAllUsers(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable).map(userMapper::toUserResponse);
        return new PageResponse<>(page);
    }

    @PreAuthorize("hasAuthority('user:read')")
    public UserResponse getUser(String id) {
        User user = userRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("User not found"));
        return userMapper.toUserResponse(user);
    }
}
