package com.gk.ratelimiterservice.controller;

import com.gk.ratelimiterservice.dto.*;
import com.gk.ratelimiterservice.service.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
@CrossOrigin(origins = "*")
@Tag(name = "Account Management", description = "Account balance, funding, and transfer APIs")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/amount")
    public ResponseEntity<Map<String, Object>> addAmount(@RequestBody AddAmountRequest request) {
        log.info("Request to add amount to account: {}", request.getAccountNumber());

        try {
            AccountResponse account = accountService.addAmount(request);
            Map<String, Object> response = successResponse("Amount added successfully", account);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transfer(@RequestBody TransferRequest request) {
        log.info("Request to transfer from {} to {}", request.getFromAccountNumber(), request.getToAccountNumber());

        try {
            TransferResponse transfer = accountService.transfer(request);
            return ResponseEntity.ok(successResponse("Transfer completed successfully", transfer));
        } catch (IllegalArgumentException e) {
            return badRequest(e);
        }
    }

    @GetMapping("/{accountNumber}/balance")
    public ResponseEntity<Map<String, Object>> checkBalance(@PathVariable String accountNumber) {
        log.info("Request to check balance for account: {}", accountNumber);

        try {
            BalanceResponse balance = accountService.checkBalance(accountNumber);
            return ResponseEntity.ok(successResponse("Balance retrieved successfully", balance));
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Daily balance check limit exceeded")) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("success", false);
                errorResponse.put("message", e.getMessage());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(errorResponse);
            }
            return badRequest(e);
        }
    }

    private Map<String, Object> successResponse(String message, Object data) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        response.put("data", data);
        return response;
    }

    private ResponseEntity<Map<String, Object>> badRequest(IllegalArgumentException e) {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("success", false);
        errorResponse.put("message", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
