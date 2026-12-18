package com.example.merchant.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.merchant.dto.request.MiniStatementRequest;
import com.example.merchant.dto.response.MiniStatementResponse;
import com.example.merchant.service.MiniStatementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/mini-statements")
@RequiredArgsConstructor
public class MiniStatementController {

    private final MiniStatementService miniStatementService;

    @PostMapping
    public ResponseEntity<MiniStatementResponse> getMiniStatement(
            @Valid @RequestBody MiniStatementRequest request) {

        return ResponseEntity.ok(
                miniStatementService.getMiniStatement(request)
        );
    }
}
