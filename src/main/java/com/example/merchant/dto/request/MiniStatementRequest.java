package com.example.merchant.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MiniStatementRequest {

    @NotBlank(message = "Account number is required")
    private String accountNumber;
}
