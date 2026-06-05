package com.zbank.creditscore.messaging.producer;

import com.zbank.creditscore.dto.RatingResultDto;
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
public class RatingResultProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${zbank.kafka.topic.rating-result}")
    private String topicName;

    public void publish(RatingResultDto resultDto) {
        try {
            String payload = objectMapper.writeValueAsString(resultDto);
            log.info("Publishing rating result for applicationId={}", resultDto.applicationId());
            kafkaTemplate.send(topicName, String.valueOf(resultDto.applicationId()), payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize credit score result", exception);
        }
    }
}
