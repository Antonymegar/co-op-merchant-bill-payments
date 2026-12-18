package com.example.merchant.service;

import org.springframework.stereotype.Service;

import com.example.merchant.dto.request.MiniStatementRequest;
import com.example.merchant.dto.response.MiniStatementResponse;
import com.example.merchant.entity.Account;
import com.example.merchant.entity.BillPayment;
import com.example.merchant.enums.AccountType;
import com.example.merchant.exception.BadRequestException;
import com.example.merchant.exception.ResourceNotFoundException;
import com.example.merchant.repository.AccountRepository;
import com.example.merchant.repository.BillPaymentRepository;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MiniStatementService {

    private final AccountRepository accountRepository;
    private final BillPaymentRepository billPaymentRepository;

    @Transactional(readOnly = true)
    public MiniStatementResponse getMiniStatement(
            MiniStatementRequest request) {

        String accountNumber = request.getAccountNumber();

        log.info("Retrieving mini statement for account: {}",
                accountNumber);

        // Find the customer account.
        Account account = accountRepository
                .findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Account not found: " + accountNumber
                        )
                );

        // Ensure this is a customer account.
        if (account.getAccountType() != AccountType.CUSTOMER) {
            throw new BadRequestException(
                    "Mini statements are only available for customer accounts"
            );
        }

        // Retrieve the latest five transactions.
        List<BillPayment> payments =
                billPaymentRepository
                        .findTop5ByCustomerAccount_AccountNumberOrderByCreatedAtDescIdDesc(
                                accountNumber
                        );

        // Convert payment entities into response DTOs.
        List<MiniStatementResponse.TransactionItem> transactions =
                payments.stream()
                        .map(payment ->
                                MiniStatementResponse.TransactionItem.builder()
                                        .reference(payment.getReference())
                                        .merchantName(
                                                payment.getMerchantAccount()
                                                        .getAccountName()
                                        )
                                        .billAmount(payment.getBillAmount())
                                        .transactionCharge(
                                                payment.getTransactionCharge()
                                        )
                                        .totalDebit(payment.getTotalDebit())
                                        .status(payment.getStatus().name())
                                        .description(payment.getDescription())
                                        .transactionDate(payment.getCreatedAt())
                                        .build()
                        )
                        .toList();

        log.info(
                "Mini statement retrieved successfully. Account: {}, Transactions: {}",
                accountNumber,
                transactions.size()
        );

        return MiniStatementResponse.builder()
                .accountNumber(account.getAccountNumber())
                .accountName(account.getAccountName())
                .availableBalance(account.getBalance())
                .transactionCount(transactions.size())
                .message(
                        transactions.isEmpty()
                                ? "No transactions found"
                                : "Mini statement retrieved successfully"
                )
                .transactions(transactions)
                .build();
    }
}
