package com.zbank.creditcard.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponseDto {

    private final String token;
    private final String type;
    private final String username;
}
