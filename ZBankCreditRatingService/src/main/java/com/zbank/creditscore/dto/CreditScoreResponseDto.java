package com.zbank.creditscore.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CreditScoreResponseDto {

    private final Long applicationId;
    private final Integer creditScore;
    private final String status;
    private final String source;
    private final String message;
}
