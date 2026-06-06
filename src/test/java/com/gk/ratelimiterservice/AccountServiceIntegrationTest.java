package com.gk.ratelimiterservice;

import com.gk.ratelimiterservice.dto.AddAmountRequest;
import com.gk.ratelimiterservice.dto.TransferRequest;
import com.gk.ratelimiterservice.entity.User;
import com.gk.ratelimiterservice.repository.AccountRepository;
import com.gk.ratelimiterservice.repository.AccountTransferRepository;
import com.gk.ratelimiterservice.repository.BalanceCheckUsageRepository;
import com.gk.ratelimiterservice.repository.UserRepository;
import com.gk.ratelimiterservice.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class AccountServiceIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountTransferRepository transferRepository;

    @Autowired
    private BalanceCheckUsageRepository balanceCheckUsageRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    public void setUp() {
        balanceCheckUsageRepository.deleteAll();
        transferRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
        createUser("user-1", "User One", "user1@example.com");
        createUser("user-2", "User Two", "user2@example.com");
    }

    @Test
    public void testAddAmountCreatesAccount() {
        var response = accountService.addAmount(AddAmountRequest.builder()
                .accountNumber("ACC-001")
                .userId("user-1")
                .amount(new BigDecimal("500.00"))
                .currency("USD")
                .build());

        assertEquals("ACC-001", response.getAccountNumber());
        assertEquals("user-1", response.getUserId());
        assertEquals(0, new BigDecimal("500.00").compareTo(response.getBalance()));
        assertEquals("USD", response.getCurrency());
    }

    @Test
    public void testAddAmountRejectsUnknownUser() {
        assertThrows(IllegalArgumentException.class, () -> accountService.addAmount(AddAmountRequest.builder()
                .accountNumber("ACC-404")
                .userId("missing-user")
                .amount(new BigDecimal("500.00"))
                .currency("USD")
                .build()));
    }

    @Test
    public void testAddAmountUpdatesExistingAccount() {
        accountService.addAmount(deposit("ACC-001", "user-1", "500.00"));

        var response = accountService.addAmount(deposit("ACC-001", "user-1", "125.50"));

        assertEquals(0, new BigDecimal("625.50").compareTo(response.getBalance()));
    }

    @Test
    public void testTransferBetweenAccounts() {
        accountService.addAmount(deposit("ACC-001", "user-1", "500.00"));
        accountService.addAmount(deposit("ACC-002", "user-2", "100.00"));

        var response = accountService.transfer(TransferRequest.builder()
                .fromAccountNumber("ACC-001")
                .toAccountNumber("ACC-002")
                .amount(new BigDecimal("150.00"))
                .build());

        assertNotNull(response.getTransferId());
        assertEquals(0, new BigDecimal("350.00").compareTo(response.getFromBalance()));
        assertEquals(0, new BigDecimal("250.00").compareTo(response.getToBalance()));
    }

    @Test
    public void testTransferRejectsInsufficientBalance() {
        accountService.addAmount(deposit("ACC-001", "user-1", "50.00"));
        accountService.addAmount(deposit("ACC-002", "user-2", "100.00"));

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(TransferRequest.builder()
                .fromAccountNumber("ACC-001")
                .toAccountNumber("ACC-002")
                .amount(new BigDecimal("150.00"))
                .build()));
    }

    @Test
    public void testBalanceCanOnlyBeCheckedFourTimesPerDay() {
        accountService.addAmount(deposit("ACC-001", "user-1", "500.00"));

        for (int i = 1; i <= 4; i++) {
            var response = accountService.checkBalance("ACC-001");
            assertEquals(i, response.getChecksUsedToday());
            assertEquals(4 - i, response.getChecksRemainingToday());
        }

        assertThrows(IllegalArgumentException.class, () -> accountService.checkBalance("ACC-001"));
    }

    private AddAmountRequest deposit(String accountNumber, String userId, String amount) {
        return AddAmountRequest.builder()
                .accountNumber(accountNumber)
                .userId(userId)
                .amount(new BigDecimal(amount))
                .currency("USD")
                .build();
    }

    private void createUser(String userId, String name, String email) {
        userRepository.save(User.builder()
                .userId(userId)
                .name(name)
                .email(email)
                .build());
    }
}
