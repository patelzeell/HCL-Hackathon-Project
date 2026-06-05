package com.zbank.creditcard.service;

import com.zbank.creditcard.dto.request.ApplicantRequestDto;
import com.zbank.creditcard.dto.response.ApplicantsResponseDto;
import com.zbank.creditcard.dto.response.CreditCardResponseDto;

public interface CreditCardService {
    ApplicantsResponseDto apply(ApplicantRequestDto applicantRequestDto);

    void processRatingResult(Long applicationId, Integer score, String status);

    CreditCardResponseDto getApplicationStatus(Long applicationId);
}
