package com.example.merchant.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BillPaymentRequest {

    @NotBlank(message = "Customer account number is required")
    private String customerAccountNumber;

    @NotBlank(message = "Merchant account number is required")
    private String merchantAccountNumber;

    @NotNull(message = "Bill amount is required")
    @DecimalMin(value = "0.01", message = "Bill amount must be greater than zero")
    private BigDecimal billAmount;

    private String description;
}
