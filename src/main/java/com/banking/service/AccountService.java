package com.banking.service;

import com.banking.dto.request.CreateAccountRequest;
import com.banking.dto.response.AccountResponse;
import com.banking.entity.Account;
import com.banking.entity.User;
import com.banking.enums.AccountStatus;
import com.banking.exception.ResourceNotFoundException;
import com.banking.exception.UnauthorizedAccountAccessException;
import com.banking.repository.AccountRepository;
import com.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String accountNumber = generateUniqueAccountNumber();

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .type(request.getType())
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .user(user)
                .build();

        Account saved = accountRepository.save(account);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return accountRepository.findAllByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountDetail(String accountNumber, String email) {
        Account account = findAndVerifyOwnership(accountNumber, email);
        return toResponse(account);
    }

    // Helper: find account and verify it belongs to the authenticated user
    public Account findAndVerifyOwnership(String accountNumber, String email) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found: " + accountNumber));

        if (!account.getUser().getEmail().equals(email)) {
            throw new UnauthorizedAccountAccessException(
                    "You do not have access to account: " + accountNumber);
        }

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new IllegalArgumentException("Account is closed: " + accountNumber);
        }

        return account;
    }

    private String generateUniqueAccountNumber() {
        String number;
        do {
            number = "BNK" + String.format("%010d", new Random().nextLong(9_999_999_999L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    public AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .type(account.getType())
                .status(account.getStatus())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
