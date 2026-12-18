package com.example.merchant.repository;

import com.example.merchant.entity.BillPayment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BillPaymentRepository
        extends JpaRepository<BillPayment, Long> {

    List<BillPayment>
    findTop5ByCustomerAccount_AccountNumberOrderByCreatedAtDescIdDesc(
            String accountNumber
    );
}
