package com.zbank.creditcard.service.impl;

import com.zbank.creditcard.constants.ApplicationConstants;
import com.zbank.creditcard.dto.request.ApplicantRequestDto;
import com.zbank.creditcard.dto.response.CreditCardResponseDto;
import com.zbank.creditcard.dto.response.ApplicantsResponseDto;
import com.zbank.creditcard.entity.Applicants;
import com.zbank.creditcard.entity.CreditCard;
import com.zbank.creditcard.entity.CreditCardApplication;
import com.zbank.creditcard.messaging.producer.CustomerApplicationEventProducer;
import com.zbank.creditcard.repository.ApplicantsRepository;
import com.zbank.creditcard.repository.CreditCardApplicationRepository;
import com.zbank.creditcard.repository.CreditCardRepository;
import com.zbank.creditcard.service.CardGenerationService;
import com.zbank.creditcard.service.CreditCardService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.NoSuchElementException;

@Service
@AllArgsConstructor
@Slf4j
public class CreditCardServiceImpl implements CreditCardService {

    private final ApplicantsRepository applicantsRepository;
    private final CreditCardApplicationRepository creditCardApplicationRepository;

    private final CreditCardRepository creditCardRepository;

    private final CardGenerationService cardGenerationService;

    private final CustomerApplicationEventProducer customerApplicationEventProducer;

    @Override
    @Transactional
    public ApplicantsResponseDto apply(ApplicantRequestDto applicantRequestDto) {
        validateApplicant(applicantRequestDto);

        Applicants applicant = Applicants.builder()
                .firstName(applicantRequestDto.getFirstName())
                .lastName(applicantRequestDto.getLastName())
                .email(applicantRequestDto.getEmail())
                .mobile(applicantRequestDto.getMobile())
                .annualSalary(applicantRequestDto.getAnnualSalary())
                .existingCreditCards(applicantRequestDto.getExistingCreditCards())
                .dob(applicantRequestDto.getDob())
                .employmentType(applicantRequestDto.getEmploymentType())
                .createdAt(LocalDateTime.now())
                .identityDocumentName(applicantRequestDto.getIdentityDocumentName())
                .identityDocumentNumber(applicantRequestDto.getIdentityDocumentNumber())
                .build();

        Applicants savedApplicant = applicantsRepository.save(applicant);

        CreditCardApplication creditCardApplication = CreditCardApplication.builder()
                .applicants(savedApplicant)
                .applicationStatus(ApplicationConstants.PENDING)
                .appliedAt(LocalDateTime.now())
                .additionalDocumentsRequired(false)
                .build();

        CreditCardApplication savedApplication = creditCardApplicationRepository.save(creditCardApplication);

        customerApplicationEventProducer.publishApplicationEvent(applicantRequestDto, savedApplication);
        return ApplicantsResponseDto.builder()
                .applicationId(savedApplication.getId())
                .customerName(savedApplicant.getFirstName() + " " + savedApplicant.getLastName())
                .status(savedApplication.getApplicationStatus())
                .creditScore(null)
                .build();
    }

    @Override
    @Transactional
    public void processRatingResult(Long applicationId, Integer score, String status) {
        Optional<CreditCardApplication> applicationOpt = creditCardApplicationRepository.findById(applicationId);

        if (applicationOpt.isEmpty()) {
            log.error("CreditCardApplication not found for ID: {}", applicationId);
            throw new NoSuchElementException("Credit application not found");
        }

        CreditCardApplication application = applicationOpt.get();
        if (ApplicationConstants.APPROVED.equalsIgnoreCase(application.getApplicationStatus())
                && creditCardRepository.findByApplication_Id(applicationId).isPresent()) {
            log.info("Application {} already processed", applicationId);
            return;
        }

        application.setCreditScore(score);

        String resolvedStatus = status != null ? status.toUpperCase() : ApplicationConstants.REJECTED;
        if (score != null && (score == 150 || score == 300 || score == 500)) {
            CardAllocation allocation = getCardAllocation(score);
            application.setCardType(allocation.cardType);
            application.setCreditLimit(allocation.limit);
            application.setApplicationStatus(ApplicationConstants.APPROVED);
            application.setAdditionalDocumentsRequired(false);
            application.setApprovedAt(LocalDateTime.now());

            String cardNumber = cardGenerationService.generateUniqueCardNumber();
            CardGenerationService.GeneratedPin generatedPin = cardGenerationService.generatePin();

            CreditCard creditCard = CreditCard.builder()
                    .cardNumber(cardNumber)
                    .cardType(allocation.cardType)
                    .cardLimit(allocation.limit)
                    .encryptedPin(generatedPin.encodedPin())
                    .temporaryPin(generatedPin.plainPin())
                    .firstLogin(true)
                    .issuedAt(LocalDateTime.now())
                    .application(application)
                    .build();

            creditCardRepository.save(creditCard);
            log.info("Credit card generated for application ID: {}", applicationId);
        } else if ((score != null && score == 50) || ApplicationConstants.ADDITIONAL_DOCS_REQUIRED.equalsIgnoreCase(resolvedStatus)) {
            application.setApplicationStatus(ApplicationConstants.ADDITIONAL_DOCS_REQUIRED);
            application.setAdditionalDocumentsRequired(true);
            application.setCardType(null);
            application.setCreditLimit(null);
        } else {
            application.setApplicationStatus(ApplicationConstants.REJECTED);
            application.setAdditionalDocumentsRequired(false);
            application.setCardType(null);
            application.setCreditLimit(null);
        }

        creditCardApplicationRepository.save(application);
    }

    @Override
    public CreditCardResponseDto getApplicationStatus(Long applicationId) {
        CreditCardApplication application = creditCardApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new NoSuchElementException("Credit application not found"));

        CreditCard creditCard = creditCardRepository.findByApplication_Id(applicationId).orElse(null);
        return CreditCardResponseDto.builder()
                .cardNumber(creditCard != null ? creditCard.getCardNumber() : null)
                .cardType(application.getCardType())
                .creditLimit(application.getCreditLimit())
                .firstTimePin(creditCard != null && Boolean.TRUE.equals(creditCard.getFirstLogin()) ? creditCard.getTemporaryPin() : null)
                .firstLoginPending(creditCard != null && Boolean.TRUE.equals(creditCard.getFirstLogin()))
                .status(application.getApplicationStatus())
                .build();
    }

    private CardAllocation getCardAllocation(Integer score) {
        return switch (score) {
            case 500 -> new CardAllocation("PLATINUM", new BigDecimal("40000"));
            case 300 -> new CardAllocation("GOLD", new BigDecimal("20000"));
            case 150 -> new CardAllocation("VISA", new BigDecimal("10000"));
            default -> throw new IllegalArgumentException("Invalid score for allocation: " + score);
        };
    }

    private record CardAllocation(String cardType, BigDecimal limit) {}

    private void validateApplicant(ApplicantRequestDto applicantRequestDto) {
        if (applicantsRepository.existsByEmail(applicantRequestDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (applicantsRepository.existsByIdentityDocumentNumber(applicantRequestDto.getIdentityDocumentNumber())) {
            throw new IllegalArgumentException("Identity document number already exists");
        }
    }
}
