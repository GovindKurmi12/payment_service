package com.gk.ratelimiterservice.service;

import com.gk.ratelimiterservice.dto.CreateUserRequest;
import com.gk.ratelimiterservice.dto.UserResponse;
import com.gk.ratelimiterservice.entity.User;
import com.gk.ratelimiterservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse createUser(CreateUserRequest request) {
        validateCreateUserRequest(request);

        if (userRepository.existsByUserId(request.getUserId())) {
            throw new IllegalArgumentException("User ID already exists: " + request.getUserId());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + request.getEmail());
        }

        User user = User.builder()
                .userId(request.getUserId())
                .name(request.getName())
                .email(request.getEmail())
                .build();

        User savedUser = userRepository.save(user);
        log.info("Created user: {}", savedUser.getUserId());
        return mapUserResponse(savedUser);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "users", key = "#userId")
    public UserResponse getUser(String userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        return mapUserResponse(user);
    }

    @Transactional(readOnly = true)
    @Cacheable("users")
    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(this::mapUserResponse).toList();
    }

    private void validateCreateUserRequest(CreateUserRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (isBlank(request.getUserId())) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (isBlank(request.getName())) {
            throw new IllegalArgumentException("Name is required");
        }
        if (isBlank(request.getEmail())) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!request.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email must be valid");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private UserResponse mapUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .name(user.getName())
                .email(user.getEmail())
                .accountCount(user.getAccounts().size())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
