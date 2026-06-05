package com.zbank.creditscore.dto;

import lombok.Builder;

@Builder
public record RatingResultDto(Long applicationId,
                              String status,
                              Integer score,
                              String cardType,
                              String failureReason) {
}
