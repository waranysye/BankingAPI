package com.banking.service;

import com.banking.dto.request.DepositRequest;
import com.banking.dto.request.TransferRequest;
import com.banking.dto.request.WithdrawRequest;
import com.banking.dto.response.TransactionResponse;
import com.banking.entity.Account;
import com.banking.entity.Transaction;
import com.banking.enums.TransactionType;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.ResourceNotFoundException;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    @Transactional
    public TransactionResponse deposit(String accountNumber, DepositRequest request, String email) {
        Account account = accountService.findAndVerifyOwnership(accountNumber, email);

        BigDecimal balanceBefore = account.getBalance();
        BigDecimal balanceAfter = balanceBefore.add(request.getAmount());

        account.setBalance(balanceAfter);
        accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .type(TransactionType.DEPOSIT)
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .description(request.getDescription() != null ? request.getDescription() : "Deposit")
                .referenceNumber(generateReference())
                .account(account)
                .build();

        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionResponse withdraw(String accountNumber, WithdrawRequest request, String email) {
        Account account = accountService.findAndVerifyOwnership(accountNumber, email);

        BigDecimal balanceBefore = account.getBalance();

        if (balanceBefore.compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Available: " + balanceBefore + ", Requested: " + request.getAmount());
        }

        BigDecimal balanceAfter = balanceBefore.subtract(request.getAmount());
        account.setBalance(balanceAfter);
        accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .type(TransactionType.WITHDRAWAL)
                .amount(request.getAmount())
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .description(request.getDescription() != null ? request.getDescription() : "Withdrawal")
                .referenceNumber(generateReference())
                .account(account)
                .build();

        return toResponse(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionResponse transfer(String accountNumber, TransferRequest request, String email) {
        if (accountNumber.equals(request.getTargetAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account sourceAccount = accountService.findAndVerifyOwnership(accountNumber, email);
        Account targetAccount = accountRepository.findByAccountNumber(request.getTargetAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Target account not found: " + request.getTargetAccountNumber()));

        accountService.validateAccountIsActive(targetAccount);

        BigDecimal sourceBefore = sourceAccount.getBalance();
        if (sourceBefore.compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Available: " + sourceBefore + ", Requested: " + request.getAmount());
        }

        BigDecimal sourceAfter = sourceBefore.subtract(request.getAmount());
        BigDecimal targetBefore = targetAccount.getBalance();
        BigDecimal targetAfter = targetBefore.add(request.getAmount());

        sourceAccount.setBalance(sourceAfter);
        targetAccount.setBalance(targetAfter);
        accountRepository.save(sourceAccount);
        accountRepository.save(targetAccount);

        String ref = generateReference();
        String desc = request.getDescription() != null ? request.getDescription() : "Transfer";

        // Outgoing transaction (source)
        Transaction txOut = Transaction.builder()
                .type(TransactionType.TRANSFER_OUT)
                .amount(request.getAmount())
                .balanceBefore(sourceBefore)
                .balanceAfter(sourceAfter)
                .description(desc)
                .referenceNumber(ref)
                .targetAccountNumber(request.getTargetAccountNumber())
                .account(sourceAccount)
                .build();

        // Incoming transaction (target)
        Transaction txIn = Transaction.builder()
                .type(TransactionType.TRANSFER_IN)
                .amount(request.getAmount())
                .balanceBefore(targetBefore)
                .balanceAfter(targetAfter)
                .description(desc)
                .referenceNumber(ref + "-IN")
                .targetAccountNumber(accountNumber)
                .account(targetAccount)
                .build();

        transactionRepository.save(txIn);
        return toResponse(transactionRepository.save(txOut));
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getHistory(String accountNumber, String email, Pageable pageable) {
        Account account = accountService.findAndVerifyOwnership(accountNumber, email);
        return transactionRepository
                .findAllByAccountIdOrderByCreatedAtDesc(account.getId(), pageable)
                .map(this::toResponse);
    }

    private String generateReference() {
        return "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
    }

    private TransactionResponse toResponse(Transaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .type(tx.getType())
                .amount(tx.getAmount())
                .balanceBefore(tx.getBalanceBefore())
                .balanceAfter(tx.getBalanceAfter())
                .description(tx.getDescription())
                .referenceNumber(tx.getReferenceNumber())
                .targetAccountNumber(tx.getTargetAccountNumber())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
