package com.zbank.creditscore.service;

import com.zbank.creditscore.dto.ApplicantRequestDto;
import com.zbank.creditscore.dto.CreditScoreResponseDto;

public interface CreditScoreService {

    CreditScoreResponseDto evaluate(Long applicationId, ApplicantRequestDto applicantRequestDto);

    CreditScoreResponseDto getScore(Long applicationId);
}
