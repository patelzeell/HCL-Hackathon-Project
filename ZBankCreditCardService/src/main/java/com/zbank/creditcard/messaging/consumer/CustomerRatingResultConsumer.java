package com.zbank.creditcard.messaging.consumer;

import com.zbank.creditcard.dto.request.RatingResultDto;
import com.zbank.creditcard.service.CreditCardService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerRatingResultConsumer {

    private final CreditCardService creditCardService;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            id = "zbank-customer-rating-result-consumer",
            topics = "${zbank.kafka.topic.customer-rating-result}",
            groupId = "${zbank.kafka.consumer.rating-result.group-id}"
    )
    public void consumeRatingResult(@Payload String payload) {
        try {
            RatingResultDto ratingResult = objectMapper.readValue(payload, RatingResultDto.class);
            log.info("Received rating result for Application ID: {}", ratingResult.applicationId());
            creditCardService.processRatingResult(ratingResult.applicationId(), ratingResult.score(), ratingResult.status());
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to deserialize credit score result", exception);
        }
    }
}
