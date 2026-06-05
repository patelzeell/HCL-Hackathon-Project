package com.zbank.creditscore.service.impl;

import com.zbank.creditscore.dto.ApplicantRequestDto;
import com.zbank.creditscore.dto.CreditScoreResponseDto;
import com.zbank.creditscore.entity.CustomerCreditScore;
import com.zbank.creditscore.repository.CustomerCreditScoreRepository;
import com.zbank.creditscore.service.CreditScoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CreditScoreServiceImpl implements CreditScoreService {

    private final CustomerCreditScoreRepository repository;

    @Override
    @Transactional
    public CreditScoreResponseDto evaluate(Long applicationId, ApplicantRequestDto applicantRequestDto) {
        int score = resolveScore(applicantRequestDto);
        String source = applicantRequestDto.getExistingCreditScore() != null ? "PROVIDED" : "CALCULATED";
        String status = score == 50 ? "ADDITIONAL_DOCS_REQUIRED" : "APPROVED";

        CustomerCreditScore record = repository.findByApplicationId(applicationId)
                .orElse(CustomerCreditScore.builder().applicationId(applicationId).build());

        record.setFirstName(applicantRequestDto.getFirstName());
        record.setLastName(applicantRequestDto.getLastName());
        record.setEmail(applicantRequestDto.getEmail());
        record.setIdentityDocumentNumber(applicantRequestDto.getIdentityDocumentNumber());
        record.setAnnualSalary(applicantRequestDto.getAnnualSalary());
        record.setExistingCreditCards(applicantRequestDto.getExistingCreditCards());
        record.setCreditScore(score);
        record.setEvaluationStatus(status);
        record.setScoreSource(source);
        record.setCalculatedAt(LocalDateTime.now());
        repository.save(record);

        return CreditScoreResponseDto.builder()
                .applicationId(applicationId)
                .creditScore(score)
                .status(status)
                .source(source)
                .message(status.equals("ADDITIONAL_DOCS_REQUIRED")
                        ? "Additional documents required"
                        : "Credit score evaluated")
                .build();
    }

    @Override
    public CreditScoreResponseDto getScore(Long applicationId) {
        CustomerCreditScore record = repository.findByApplicationId(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Credit score not found"));

        return CreditScoreResponseDto.builder()
                .applicationId(applicationId)
                .creditScore(record.getCreditScore())
                .status(record.getEvaluationStatus())
                .source(record.getScoreSource())
                .message("Credit score retrieved")
                .build();
    }

    private int resolveScore(ApplicantRequestDto request) {
        if (request.getExistingCreditScore() != null) {
            return request.getExistingCreditScore();
        }
        if (request.getExistingCreditCards() != null && request.getExistingCreditCards() >= 2) {
            return 300;
        }
        if (request.getAnnualSalary() != null && request.getAnnualSalary().doubleValue() > 200000d) {
            return 500;
        }
        if (request.getAnnualSalary() != null && request.getAnnualSalary().doubleValue() > 50000d) {
            return 150;
        }
        return 50;
    }
}
