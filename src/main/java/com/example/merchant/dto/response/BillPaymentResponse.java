package com.example.merchant.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class BillPaymentResponse {

    private String reference;

    private String customerAccountNumber;

    private String merchantAccountNumber;

    private String merchantName;

    private BigDecimal billAmount;

    private BigDecimal transactionCharge;

    private BigDecimal totalDebit;

    private String status;

    private String description;

    private LocalDateTime paymentDate;
}