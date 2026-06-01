package com.banking.service;

import com.banking.dto.request.CreateAccountRequest;
import com.banking.dto.response.AccountResponse;
import com.banking.entity.Account;
import com.banking.entity.User;
import com.banking.enums.AccountStatus;
import com.banking.enums.AccountType;
import com.banking.repository.AccountRepository;
import com.banking.repository.TransactionRepository;
import com.banking.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AccountService accountService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(10L)
                .fullName("Test User")
                .email("test@example.com")
                .password("secret")
                .build();
    }

    @Test
    void createAccount_shouldReturnCreatedAccountResponse() {
        CreateAccountRequest request = new CreateAccountRequest();
        request.setType(AccountType.SAVINGS);

        Account savedAccount = Account.builder()
                .id(1L)
                .accountNumber("BNK0000000001")
                .type(AccountType.SAVINGS)
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .user(user)
                .build();

        given(userRepository.findByEmail(anyString())).willReturn(Optional.of(user));
        given(accountRepository.existsByAccountNumber(anyString())).willReturn(false);
        given(accountRepository.save(any(Account.class))).willReturn(savedAccount);

        AccountResponse response = accountService.createAccount(request, "test@example.com");

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getType()).isEqualTo(AccountType.SAVINGS);
        assertThat(response.getStatus()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(response.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void getMyAccounts_shouldReturnAccountList() {
        Account account = Account.builder()
                .id(1L)
                .accountNumber("BNK0000000002")
                .type(AccountType.CHECKING)
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.valueOf(50))
                .user(user)
                .build();

        given(userRepository.findByEmail(anyString())).willReturn(Optional.of(user));
        given(accountRepository.findAllByUserId(10L)).willReturn(List.of(account));

        List<AccountResponse> responses = accountService.getMyAccounts("test@example.com");

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getAccountNumber()).isEqualTo("BNK0000000002");
        assertThat(responses.get(0).getBalance()).isEqualByComparingTo(BigDecimal.valueOf(50));
    }

    @Test
    void getAccountSummary_shouldReturnRecentTransactions() {
        Account account = Account.builder()
                .id(1L)
                .accountNumber("BNK0000000002")
                .type(AccountType.CHECKING)
                .status(AccountStatus.ACTIVE)
                .balance(BigDecimal.valueOf(150))
                .user(user)
                .build();

        com.banking.entity.Transaction transaction = com.banking.entity.Transaction.builder()
                .id(100L)
                .type(com.banking.enums.TransactionType.DEPOSIT)
                .amount(BigDecimal.valueOf(150))
                .balanceBefore(BigDecimal.ZERO)
                .balanceAfter(BigDecimal.valueOf(150))
                .referenceNumber("TXN-12345")
                .account(account)
                .build();

        given(accountRepository.findByAccountNumber(anyString())).willReturn(Optional.of(account));
        given(transactionRepository.findAllByAccountIdOrderByCreatedAtDesc(1L, org.springframework.data.domain.PageRequest.of(0, 5)))
                .willReturn(new org.springframework.data.domain.PageImpl<>(List.of(transaction)));

        var summary = accountService.getAccountSummary("BNK0000000002", "test@example.com");

        assertThat(summary).isNotNull();
        assertThat(summary.getRecentTransactions()).hasSize(1);
        assertThat(summary.getRecentTransactions().get(0).getReferenceNumber()).isEqualTo("TXN-12345");
    }
}
