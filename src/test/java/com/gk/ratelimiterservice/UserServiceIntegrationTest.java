package com.gk.ratelimiterservice;

import com.gk.ratelimiterservice.dto.CreateUserRequest;
import com.gk.ratelimiterservice.repository.AccountRepository;
import com.gk.ratelimiterservice.repository.UserRepository;
import com.gk.ratelimiterservice.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @BeforeEach
    public void setUp() {
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    public void testCreateUser() {
        var response = userService.createUser(createUserRequest("user-1", "User One", "user1@example.com"));

        assertEquals("user-1", response.getUserId());
        assertEquals("User One", response.getName());
        assertEquals("user1@example.com", response.getEmail());
        assertEquals(0, response.getAccountCount());
    }

    @Test
    public void testCreateUserRejectsDuplicateUserId() {
        userService.createUser(createUserRequest("user-1", "User One", "user1@example.com"));

        assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(createUserRequest("user-1", "User Two", "user2@example.com")));
    }

    @Test
    public void testCreateUserRejectsDuplicateEmail() {
        userService.createUser(createUserRequest("user-1", "User One", "user1@example.com"));

        assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(createUserRequest("user-2", "User Two", "user1@example.com")));
    }

    private CreateUserRequest createUserRequest(String userId, String name, String email) {
        return CreateUserRequest.builder()
                .userId(userId)
                .name(name)
                .email(email)
                .build();
    }
}
