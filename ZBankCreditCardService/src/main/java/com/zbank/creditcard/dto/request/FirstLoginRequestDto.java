package com.zbank.creditcard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FirstLoginRequestDto {

    @NotBlank
    private String cardNumber;

    @NotBlank
    @Pattern(
            regexp = "^[0-9]{4}$",
            message = "PIN must be 4 digits"
    )
    private String firstTimePin;

    @NotBlank
    @Pattern(
            regexp = "^[0-9]{4}$",
            message = "New PIN must be 4 digits"
    )
    private String newPin;

    @NotBlank
    @Pattern(
            regexp = "^[0-9]{4}$",
            message = "Confirm PIN must be 4 digits"
    )
    private String confirmNewPin;

    @NotBlank(message = "Document id is required")
    @Pattern(regexp = "^[A-Za-z0-9-]{5,20}$", message = "Document id must be 5 to 20 alphanumeric characters")
    private String documentId;
}
