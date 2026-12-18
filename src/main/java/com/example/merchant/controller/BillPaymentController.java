package com.example.merchant.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.merchant.dto.request.BillPaymentRequest;
import com.example.merchant.dto.response.BillPaymentResponse;
import com.example.merchant.service.BillPaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bill-payments")
@RequiredArgsConstructor
public class BillPaymentController {

    private final BillPaymentService billPaymentService;

    @PostMapping
    public ResponseEntity<BillPaymentResponse> makePayment(
            @Valid @RequestBody BillPaymentRequest request) {

        BillPaymentResponse response =
                billPaymentService.makePayment(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}
