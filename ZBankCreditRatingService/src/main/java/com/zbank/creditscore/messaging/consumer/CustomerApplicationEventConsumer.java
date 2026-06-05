package com.zbank.creditscore.messaging.consumer;

import com.zbank.creditscore.dto.ApplicantRequestDto;
import com.zbank.creditscore.dto.RatingResultDto;
import com.zbank.creditscore.messaging.consumer.event.CustomerApplicationEvent;
import com.zbank.creditscore.messaging.producer.RatingResultProducer;
import com.zbank.creditscore.service.CreditScoreService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerApplicationEventConsumer {

    private final CreditScoreService creditScoreService;
    private final RatingResultProducer ratingResultProducer;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            id = "zbank-customer-application-event-consumer",
            topics = "${zbank.kafka.topic.customer-application}",
            groupId = "${spring.kafka.consumer.group-id:credit-score-group}"
    )
    public void consumeCustomerApplicationEvent(String payload) {
        try {
            CustomerApplicationEvent event = objectMapper.readValue(payload, CustomerApplicationEvent.class);
            log.info("Processing event for applicationId={}", event.applicationId());
            ApplicantRequestDto dto = event.applicantData();
            var response = creditScoreService.evaluate(event.applicationId(), dto);
            ratingResultProducer.publish(RatingResultDto.builder()
                    .applicationId(event.applicationId())
                    .status(response.getStatus())
                    .score(response.getCreditScore())
                    .cardType(null)
                    .failureReason(response.getMessage())
                    .build());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to deserialize customer application event", exception);
        }
    }
}
