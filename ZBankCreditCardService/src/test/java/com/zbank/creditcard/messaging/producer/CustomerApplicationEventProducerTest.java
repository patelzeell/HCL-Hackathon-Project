package com.zbank.creditcard.messaging.producer;

import com.zbank.creditcard.dto.request.ApplicantRequestDto;
import com.zbank.creditcard.entity.CreditCardApplication;
import com.zbank.creditcard.messaging.event.CustomerApplicationEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CustomerApplicationEventProducerTest {

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Spy
    private ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @InjectMocks
    private CustomerApplicationEventProducer producer;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(producer, "topicName", "test-topic");
    }

    @Test
    void shouldPublishEventWithCorrectData() throws Exception {
        ApplicantRequestDto dto = ApplicantRequestDto.builder()
                .firstName("Bob")
                .lastName("Builder")
                .email("bob@zbank.com")
                .dob(LocalDate.of(1995, 1, 1))
                .annualSalary(new BigDecimal("60000"))
                .existingCreditCards(1)
                .identityDocumentName("Passport")
                .identityDocumentNumber("PASS-12345")
                .build();

        CreditCardApplication application = CreditCardApplication.builder()
                .id(1L)
                .build();

        producer.publishApplicationEvent(dto, application);

        ArgumentCaptor<String> payloadCaptor = ArgumentCaptor.forClass(String.class);
        
        verify(kafkaTemplate).send(eq("test-topic"), anyString(), payloadCaptor.capture());

        CustomerApplicationEvent capturedEvent = objectMapper.readValue(payloadCaptor.getValue(), CustomerApplicationEvent.class);
        
        assertEquals("CREDIT_SCORE_EVALUATION_STARTED", capturedEvent.eventType());
        assertEquals("Bob", capturedEvent.applicantData().getFirstName());
        assertEquals(new BigDecimal("60000"), capturedEvent.applicantData().getAnnualSalary());
        assertEquals(1L, capturedEvent.applicationId());
    }
}
