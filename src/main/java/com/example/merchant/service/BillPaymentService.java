package com.example.merchant.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import org.springframework.stereotype.Service;

import com.example.merchant.dto.request.BillPaymentRequest;
import com.example.merchant.dto.response.BillPaymentResponse;
import com.example.merchant.entity.Account;
import com.example.merchant.entity.BillPayment;
import com.example.merchant.enums.AccountType;
import com.example.merchant.enums.PaymentStatus;
import com.example.merchant.exception.BadRequestException;
import com.example.merchant.exception.ResourceNotFoundException;
import com.example.merchant.repository.AccountRepository;
import com.example.merchant.repository.BillPaymentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class BillPaymentService {

    private final AccountRepository accountRepository;
    private final BillPaymentRepository billPaymentRepository;

    @Value("${bank.transaction.charge}")
    private BigDecimal transactionCharge;

    @Value("${bank.fee-account-number}")
    private String feeAccountNumber;

    @Transactional
    public BillPaymentResponse makePayment(BillPaymentRequest request) {

        log.info("Bill payment initiated for customer account: {}",
                request.getCustomerAccountNumber());

        String customerNumber = request.getCustomerAccountNumber();
        String merchantNumber = request.getMerchantAccountNumber();

        if (customerNumber.equals(merchantNumber)) {
            throw new BadRequestException(
                    "Customer and merchant accounts cannot be the same"
            );
        }

        if (merchantNumber.equals(feeAccountNumber)
                || customerNumber.equals(feeAccountNumber)) {
            throw new BadRequestException(
                    "The bank fee account cannot participate as a customer or merchant"
            );
        }

        BigDecimal billAmount = request.getBillAmount();

        BigDecimal totalDebit = billAmount.add(transactionCharge);

        // Acquire account locks in a consistent order.
        List<String> accountNumbers = new ArrayList<>(
                Arrays.asList(
                        customerNumber,
                        merchantNumber,
                        feeAccountNumber
                )
        );

        Collections.sort(accountNumbers);

        Map<String, Account> lockedAccounts = new HashMap<>();

        for (String accountNumber : accountNumbers) {

            Account account = accountRepository
                    .findByAccountNumberForUpdate(accountNumber)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Account not found: " + accountNumber
                            )
                    );

            lockedAccounts.put(accountNumber, account);
        }

        Account customer = lockedAccounts.get(customerNumber);
        Account merchant = lockedAccounts.get(merchantNumber);
        Account feeAccount = lockedAccounts.get(feeAccountNumber);

        // Validate account types.
        if (customer.getAccountType() != AccountType.CUSTOMER) {
            throw new BadRequestException(
                    "The paying account must be a customer account"
            );
        }

        if (merchant.getAccountType() != AccountType.MERCHANT) {
            throw new BadRequestException(
                    "The receiving account must be a merchant account"
            );
        }

        if (feeAccount.getAccountType() != AccountType.BANK_FEE) {
            throw new BadRequestException(
                    "Configured fee account is not a bank fee account"
            );
        }

        // Validate available funds.
        if (customer.getBalance().compareTo(totalDebit) < 0) {

            log.warn("Insufficient funds for customer account: {}",
                    customerNumber);

            throw new BadRequestException(
                    "Insufficient funds. Required amount: " + totalDebit
            );
        }

        // Debit customer: bill amount + transaction charge.
        customer.setBalance(
                customer.getBalance().subtract(totalDebit)
        );

        // Credit merchant: bill amount only.
        merchant.setBalance(
                merchant.getBalance().add(billAmount)
        );

        // Credit bank: transaction charge.
        feeAccount.setBalance(
                feeAccount.getBalance().add(transactionCharge)
        );

        // Create the payment record.
        BillPayment payment = new BillPayment();

        payment.setReference(UUID.randomUUID().toString());
        payment.setCustomerAccount(customer);
        payment.setMerchantAccount(merchant);
        payment.setFeeAccount(feeAccount);
        payment.setBillAmount(billAmount);
        payment.setTransactionCharge(transactionCharge);
        payment.setTotalDebit(totalDebit);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setDescription(request.getDescription());

        // Persist all balance changes and payment record.
        accountRepository.saveAll(
                List.of(customer, merchant, feeAccount)
        );

        BillPayment savedPayment =
                billPaymentRepository.save(payment);

        log.info(
                "Bill payment completed. Reference: {}, Amount: {}, Charge: {}",
                savedPayment.getReference(),
                billAmount,
                transactionCharge
        );

        return BillPaymentResponse.builder()
                .reference(savedPayment.getReference())
                .customerAccountNumber(customer.getAccountNumber())
                .merchantAccountNumber(merchant.getAccountNumber())
                .merchantName(merchant.getAccountName())
                .billAmount(billAmount)
                .transactionCharge(transactionCharge)
                .totalDebit(totalDebit)
                .status(savedPayment.getStatus().name())
                .description(savedPayment.getDescription())
                .paymentDate(savedPayment.getCreatedAt())
                .build();
    }
}
