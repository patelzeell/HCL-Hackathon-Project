package com.zbank.creditcard.messaging.producer;

import com.zbank.creditcard.dto.request.ApplicantRequestDto;
import com.zbank.creditcard.entity.CreditCardApplication;
import com.zbank.creditcard.messaging.event.CustomerApplicationEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerApplicationEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${zbank.kafka.topic.customer-application:customerapplicationevent}")
    private String topicName;

    public void publishApplicationEvent(ApplicantRequestDto applicantDto, CreditCardApplication application) {
        CustomerApplicationEvent event = CustomerApplicationEvent.builder()
                .applicationId(application.getId())
                .eventType("CREDIT_SCORE_EVALUATION_STARTED")
                .applicantData(applicantDto)
                .build();

        try {
            String payload = objectMapper.writeValueAsString(event);
            log.info("Publishing event to topic {}: applicationId={}", topicName, event.applicationId());
            kafkaTemplate.send(topicName, String.valueOf(event.applicationId()), payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize customer application event", exception);
        }
    }
}
