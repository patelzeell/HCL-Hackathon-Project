package com.zbank.creditscore.service.impl;

import com.zbank.creditscore.dto.ApplicantRequestDto;
import com.zbank.creditscore.entity.CustomerCreditScore;
import com.zbank.creditscore.repository.CustomerCreditScoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditScoreServiceImplTest {

    @Mock
    private CustomerCreditScoreRepository repository;

    @InjectMocks
    private CreditScoreServiceImpl creditScoreService;

    @Test
    void evaluatesScoreFromSalaryWhenNoExistingScoreIsProvided() {
        ApplicantRequestDto request = ApplicantRequestDto.builder()
                .firstName("Alice")
                .lastName("Wonderland")
                .email("alice@zbank.com")
                .annualSalary(new BigDecimal("120000"))
                .existingCreditCards(1)
                .identityDocumentName("Passport")
                .identityDocumentNumber("PASS-12345")
                .build();

        when(repository.findByApplicationId(10L)).thenReturn(Optional.empty());
        when(repository.save(org.mockito.ArgumentMatchers.any(CustomerCreditScore.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = creditScoreService.evaluate(10L, request);

        assertThat(response.getCreditScore()).isEqualTo(150);
        assertThat(response.getStatus()).isEqualTo("APPROVED");
        assertThat(response.getSource()).isEqualTo("CALCULATED");
    }
}
