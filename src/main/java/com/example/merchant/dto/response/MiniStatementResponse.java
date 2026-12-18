package com.example.merchant.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MiniStatementResponse {

    private String accountNumber;

    private String accountName;

    private BigDecimal availableBalance;

    private int transactionCount;

    private String message;

    private List<TransactionItem> transactions;

    @Getter
    @Builder
    public static class TransactionItem {

        private String reference;

        private String merchantName;

        private BigDecimal billAmount;

        private BigDecimal transactionCharge;

        private BigDecimal totalDebit;

        private String status;

        private String description;

        private LocalDateTime transactionDate;
    }
}
