package com.zbank.creditcard.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApplicantsResponseDto {

    private final Long applicationId;
    private final String customerName;
    private final String status;
    private final Integer creditScore;
}
