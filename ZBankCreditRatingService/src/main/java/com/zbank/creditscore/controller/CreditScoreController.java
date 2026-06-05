package com.zbank.creditscore.controller;

import com.zbank.creditscore.dto.ApplicantRequestDto;
import com.zbank.creditscore.dto.CreditScoreResponseDto;
import com.zbank.creditscore.service.CreditScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/credit-scores")
public class CreditScoreController {

    private final CreditScoreService creditScoreService;

    @PostMapping("/{applicationId}")
    public ResponseEntity<CreditScoreResponseDto> evaluate(@PathVariable Long applicationId,
                                                           @Valid @RequestBody ApplicantRequestDto request) {
        return ResponseEntity.ok(creditScoreService.evaluate(applicationId, request));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<CreditScoreResponseDto> getScore(@PathVariable Long applicationId) {
        return ResponseEntity.ok(creditScoreService.getScore(applicationId));
    }
}
