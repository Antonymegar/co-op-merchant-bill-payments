package com.example.merchant.service;

import org.springframework.stereotype.Service;

import com.example.merchant.dto.request.CreateAccountRequest;
import com.example.merchant.dto.response.AccountResponse;
import com.example.merchant.entity.Account;
import com.example.merchant.repository.AccountRepository;
import com.example.merchant.exception.BadRequestException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {

        log.info("Registering account: {}", request.getAccountNumber());

        if (accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new BadRequestException("Account number already exists");
        }

        Account account = new Account();

        account.setAccountNumber(request.getAccountNumber());
        account.setAccountName(request.getAccountName());
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getOpeningBalance());

        Account savedAccount = accountRepository.save(account);

        log.info("Account registered successfully. ID: {}",
                savedAccount.getId());

        return mapToResponse(savedAccount);
    }

    private AccountResponse mapToResponse(Account account) {

        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .accountName(account.getAccountName())
                .accountType(account.getAccountType().name())
                .balance(account.getBalance())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
