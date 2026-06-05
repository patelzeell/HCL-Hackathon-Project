package com.zbank.creditcard.contoller;

import com.zbank.creditcard.dto.request.ApplicantRequestDto;
import com.zbank.creditcard.dto.response.ApplicantsResponseDto;
import com.zbank.creditcard.dto.response.CreditCardResponseDto;
import com.zbank.creditcard.service.CreditCardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/applications")
public class CreditCardController {

    private final CreditCardService creditCardService;

    @PostMapping
    public ResponseEntity<ApplicantsResponseDto> apply(@Valid @RequestBody ApplicantRequestDto applicantRequestDto) {
        return ResponseEntity.ok(creditCardService.apply(applicantRequestDto));
    }

    @GetMapping("/{applicationId}")
    public ResponseEntity<CreditCardResponseDto> getStatus(@PathVariable Long applicationId) {
        return ResponseEntity.ok(creditCardService.getApplicationStatus(applicationId));
    }
}
