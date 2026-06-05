package com.zbank.creditcard.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CreditCardResponseDto {

    private final String cardNumber;
    private final String cardType;
    private final BigDecimal creditLimit;
    private final String firstTimePin;
    private final boolean firstLoginPending;
    private final String status;
}
