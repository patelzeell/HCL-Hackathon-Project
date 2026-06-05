package com.zbank.creditcard.service.impl;

import com.zbank.creditcard.constants.ApplicationConstants;
import com.zbank.creditcard.dto.request.ApplicantRequestDto;
import com.zbank.creditcard.entity.Applicants;
import com.zbank.creditcard.entity.CreditCard;
import com.zbank.creditcard.entity.CreditCardApplication;
import com.zbank.creditcard.messaging.producer.CustomerApplicationEventProducer;
import com.zbank.creditcard.repository.ApplicantsRepository;
import com.zbank.creditcard.repository.CreditCardApplicationRepository;
import com.zbank.creditcard.repository.CreditCardRepository;
import com.zbank.creditcard.service.CardGenerationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditCardServiceImplTest {

    @Mock
    private ApplicantsRepository applicantsRepository;

    @Mock
    private CreditCardApplicationRepository creditCardApplicationRepository;

    @Mock
    private CreditCardRepository creditCardRepository;

    @Mock
    private CardGenerationService cardGenerationService;

    @Mock
    private CustomerApplicationEventProducer customerApplicationEventProducer;

    @InjectMocks
    private CreditCardServiceImpl creditCardService;

    @Test
    void applyCreatesPendingApplicationAndPublishesKafkaEvent() {
        ApplicantRequestDto request = ApplicantRequestDto.builder()
                .firstName("Alice")
                .lastName("Wonderland")
                .email("alice@zbank.com")
                .mobile("9876543210")
                .dob(LocalDate.of(1995, 1, 1))
                .employmentType("SALARIED")
                .annualSalary(new BigDecimal("120000"))
                .existingCreditCards(1)
                .identityDocumentName("Passport")
                .identityDocumentNumber("PASS-12345")
                .aadharNumber("234567890123")
                .panNumber("ABCDE1234F")
                .build();

        Applicants savedApplicant = Applicants.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Wonderland")
                .build();

        when(applicantsRepository.existsByEmail("alice@zbank.com")).thenReturn(false);
        when(applicantsRepository.existsByIdentityDocumentNumber("PASS-12345")).thenReturn(false);
        when(applicantsRepository.save(any(Applicants.class))).thenReturn(savedApplicant);
        when(creditCardApplicationRepository.save(any(CreditCardApplication.class)))
                .thenAnswer(invocation -> {
                    CreditCardApplication application = invocation.getArgument(0);
                    application.setId(10L);
                    return application;
                });

        var response = creditCardService.apply(request);

        assertThat(response.getApplicationId()).isEqualTo(10L);
        assertThat(response.getStatus()).isEqualTo(ApplicationConstants.PENDING);
        verify(customerApplicationEventProducer).publishApplicationEvent(any(ApplicantRequestDto.class), any(CreditCardApplication.class));
    }

    @Test
    void processRatingResultApprovesApplicationAndCreatesCard() {
        Applicants applicants = Applicants.builder()
                .id(1L)
                .identityDocumentNumber("PASS-12345")
                .build();
        CreditCardApplication application = CreditCardApplication.builder()
                .id(10L)
                .applicants(applicants)
                .applicationStatus(ApplicationConstants.PENDING)
                .build();

        when(creditCardApplicationRepository.findById(10L)).thenReturn(Optional.of(application));
        when(cardGenerationService.generateUniqueCardNumber()).thenReturn("4111111111111111");
        when(cardGenerationService.generatePin()).thenReturn(new CardGenerationService.GeneratedPin("1234", "encoded-pin"));

        creditCardService.processRatingResult(10L, 500, "APPROVED");

        ArgumentCaptor<CreditCard> cardCaptor = ArgumentCaptor.forClass(CreditCard.class);
        verify(creditCardRepository).save(cardCaptor.capture());
        assertThat(application.getApplicationStatus()).isEqualTo(ApplicationConstants.APPROVED);
        assertThat(application.getCardType()).isEqualTo("PLATINUM");
        assertThat(cardCaptor.getValue().getEncryptedPin()).isEqualTo("encoded-pin");
        assertThat(cardCaptor.getValue().getFirstLogin()).isTrue();
    }
}
