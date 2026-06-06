package com.gk.ratelimiterservice.service;

import com.gk.ratelimiterservice.dto.*;
import com.gk.ratelimiterservice.entity.Account;
import com.gk.ratelimiterservice.entity.AccountTransfer;
import com.gk.ratelimiterservice.entity.BalanceCheckUsage;
import com.gk.ratelimiterservice.entity.User;
import com.gk.ratelimiterservice.repository.AccountRepository;
import com.gk.ratelimiterservice.repository.AccountTransferRepository;
import com.gk.ratelimiterservice.repository.BalanceCheckUsageRepository;
import com.gk.ratelimiterservice.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@Transactional
public class AccountService {

    private static final int DAILY_BALANCE_CHECK_LIMIT = 4;

    private final AccountRepository accountRepository;
    private final AccountTransferRepository transferRepository;
    private final BalanceCheckUsageRepository balanceCheckUsageRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository,
                          AccountTransferRepository transferRepository,
                          BalanceCheckUsageRepository balanceCheckUsageRepository,
                          UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.balanceCheckUsageRepository = balanceCheckUsageRepository;
        this.userRepository = userRepository;
    }

    public AccountResponse addAmount(AddAmountRequest request) {
        validateAddAmountRequest(request);

        User user = userRepository.findByUserId(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + request.getUserId()));

        Account account = accountRepository.findByAccountNumberForUpdate(request.getAccountNumber())
                .orElseGet(() -> Account.builder()
                        .accountNumber(request.getAccountNumber())
                        .user(user)
                        .balance(BigDecimal.ZERO)
                        .currency(normalizeCurrency(request.getCurrency()))
                        .build());

        if (!account.getUser().getUserId().equals(request.getUserId())) {
            throw new IllegalArgumentException("Account belongs to a different user");
        }

        account.setBalance(account.getBalance().add(request.getAmount()));
        Account savedAccount = accountRepository.save(account);
        log.info("Added amount {} to account {}", request.getAmount(), request.getAccountNumber());

        return mapAccountResponse(savedAccount);
    }

    public TransferResponse transfer(TransferRequest request) {
        validateTransferRequest(request);

        List<String> accountNumbers = List.of(request.getFromAccountNumber(), request.getToAccountNumber()).stream()
                .sorted(Comparator.naturalOrder())
                .toList();

        Account firstLockedAccount = getLockedAccount(accountNumbers.get(0));
        Account secondLockedAccount = getLockedAccount(accountNumbers.get(1));

        Account fromAccount = firstLockedAccount.getAccountNumber().equals(request.getFromAccountNumber())
                ? firstLockedAccount
                : secondLockedAccount;
        Account toAccount = firstLockedAccount.getAccountNumber().equals(request.getToAccountNumber())
                ? firstLockedAccount
                : secondLockedAccount;

        if (!fromAccount.getCurrency().equals(toAccount.getCurrency())) {
            throw new IllegalArgumentException("Cannot transfer between accounts with different currencies");
        }

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        AccountTransfer transfer = AccountTransfer.builder()
                .transferId("TRF-" + UUID.randomUUID())
                .fromAccountNumber(fromAccount.getAccountNumber())
                .toAccountNumber(toAccount.getAccountNumber())
                .amount(request.getAmount())
                .currency(fromAccount.getCurrency())
                .build();
        AccountTransfer savedTransfer = transferRepository.save(transfer);

        log.info("Transferred {} from {} to {}", request.getAmount(), fromAccount.getAccountNumber(), toAccount.getAccountNumber());
        return TransferResponse.builder()
                .transferId(savedTransfer.getTransferId())
                .fromAccountNumber(fromAccount.getAccountNumber())
                .toAccountNumber(toAccount.getAccountNumber())
                .amount(savedTransfer.getAmount())
                .currency(savedTransfer.getCurrency())
                .fromBalance(fromAccount.getBalance())
                .toBalance(toAccount.getBalance())
                .build();
    }

    public BalanceResponse checkBalance(String accountNumber) {
        if (isBlank(accountNumber)) {
            throw new IllegalArgumentException("Account number is required");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

        LocalDate today = LocalDate.now();
        BalanceCheckUsage usage = balanceCheckUsageRepository
                .findByAccountNumberAndUsageDate(accountNumber, today)
                .orElseGet(() -> BalanceCheckUsage.builder()
                        .accountNumber(accountNumber)
                        .usageDate(today)
                        .checkCount(0)
                        .build());

        if (usage.getCheckCount() >= DAILY_BALANCE_CHECK_LIMIT) {
            throw new IllegalArgumentException("Daily balance check limit exceeded. Maximum 4 checks per day allowed.");
        }

        usage.setCheckCount(usage.getCheckCount() + 1);
        balanceCheckUsageRepository.save(usage);

        return BalanceResponse.builder()
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .checksUsedToday(usage.getCheckCount())
                .checksRemainingToday(DAILY_BALANCE_CHECK_LIMIT - usage.getCheckCount())
                .build();
    }

    private Account getLockedAccount(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
    }

    private void validateAddAmountRequest(AddAmountRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (isBlank(request.getAccountNumber())) {
            throw new IllegalArgumentException("Account number is required");
        }
        if (isBlank(request.getUserId())) {
            throw new IllegalArgumentException("User ID is required");
        }
        validateAmount(request.getAmount());
    }

    private void validateTransferRequest(TransferRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (isBlank(request.getFromAccountNumber())) {
            throw new IllegalArgumentException("From account number is required");
        }
        if (isBlank(request.getToAccountNumber())) {
            throw new IllegalArgumentException("To account number is required");
        }
        if (request.getFromAccountNumber().equals(request.getToAccountNumber())) {
            throw new IllegalArgumentException("From and to accounts must be different");
        }
        validateAmount(request.getAmount());
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }
    }

    private String normalizeCurrency(String currency) {
        return isBlank(currency) ? "USD" : currency.trim().toUpperCase();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private AccountResponse mapAccountResponse(Account account) {
        return AccountResponse.builder()
                .accountNumber(account.getAccountNumber())
                .userId(account.getUser().getUserId())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
