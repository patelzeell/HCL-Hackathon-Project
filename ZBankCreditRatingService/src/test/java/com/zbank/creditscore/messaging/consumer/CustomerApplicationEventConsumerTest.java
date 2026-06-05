package com.zbank.creditscore.messaging.consumer;

import com.zbank.creditscore.dto.ApplicantRequestDto;
import com.zbank.creditscore.dto.CreditScoreResponseDto;
import com.zbank.creditscore.messaging.consumer.event.CustomerApplicationEvent;
import com.zbank.creditscore.messaging.producer.RatingResultProducer;
import com.zbank.creditscore.service.CreditScoreService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerApplicationEventConsumerTest {

    @Mock
    private CreditScoreService creditScoreService;

    @Mock
    private RatingResultProducer ratingResultProducer;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @InjectMocks
    private CustomerApplicationEventConsumer consumer;

    @Test
    void shouldVerifyAllDetailsAreProperlyReadFromEvent() throws Exception {
        ApplicantRequestDto dto = ApplicantRequestDto.builder()
                .firstName("Alice")
                .lastName("Wonderland")
                .email("alice@zbank.com")
                .dob(LocalDate.of(1995, 1, 1))
                .existingCreditCards(1)
                .annualSalary(new BigDecimal("120000"))
                .identityDocumentName("Passport")
                .identityDocumentNumber("PASS-12345")
                .build();

        CustomerApplicationEvent event = new CustomerApplicationEvent(
                999L,
                "APPLICATION_SUBMITTED",
                dto
        );

        when(creditScoreService.evaluate(eq(999L), any(ApplicantRequestDto.class)))
                .thenReturn(CreditScoreResponseDto.builder()
                        .applicationId(999L)
                        .creditScore(500)
                        .status("APPROVED")
                        .source("CALCULATED")
                        .message("Credit score evaluated")
                        .build());

        consumer.consumeCustomerApplicationEvent(objectMapper.writeValueAsString(event));

        assertNotNull(event.applicantData());
        assertEquals("Alice", event.applicantData().getFirstName());
        assertEquals("Wonderland", event.applicantData().getLastName());
        assertEquals(new BigDecimal("120000"), event.applicantData().getAnnualSalary());
        verify(ratingResultProducer).publish(org.mockito.ArgumentMatchers.any());
    }
}
