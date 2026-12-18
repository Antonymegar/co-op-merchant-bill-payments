package com.example.merchant.entity;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.example.merchant.enums.PaymentStatus;

@Entity
@Table(
    name = "bill_payments",
    indexes = {
        @Index(name = "idx_payment_reference", columnList = "reference"),
        @Index(name = "idx_payment_customer_date",
               columnList = "customer_account_id, created_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class BillPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_account_id", nullable = false)
    private Account customerAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "merchant_account_id", nullable = false)
    private Account merchantAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_account_id", nullable = false)
    private Account feeAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal billAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal transactionCharge;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalDebit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
