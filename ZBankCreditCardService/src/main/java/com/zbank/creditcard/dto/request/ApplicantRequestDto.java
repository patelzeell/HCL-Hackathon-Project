package com.zbank.creditcard.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicantRequestDto {
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50)
    private String lastName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @Pattern(
            regexp = "^[0-9]{10}$",
            message = "Mobile number must be 10 digits"
    )
    private String mobile;

    @Past(message = "DOB must be in past")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dob;

    @NotBlank(message = "Employment type required")
    private String employmentType;

    @Positive(message = "Salary must be positive")
    private BigDecimal annualSalary;

    @NotNull(message = "Existing credit card count is required")
    @Min(value = 0, message = "Existing credit cards cannot be negative")
    @Max(value = 10, message = "Existing credit cards cannot exceed 10")
    private Integer existingCreditCards;

    @NotBlank(message = "Identity document name is required")
    @Size(min = 2, max = 50, message = "Identity document name must be between 2 and 50 characters")
    private String identityDocumentName;

    @NotBlank(message = "Identity document number is required")
    @Pattern(regexp = "^[A-Za-z0-9-]{5,20}$", message = "Identity document number must be 5 to 20 alphanumeric characters")
    private String identityDocumentNumber;

    @NotBlank(message = "Aadhar number is required")
    @Pattern(
            regexp = "^[2-9]{1}[0-9]{11}$",
            message = "Aadhar number must be 12 digits and cannot start with 0 or 1"
    )
    private String aadharNumber;

    @NotBlank(message = "PAN number is required")
    @Pattern(
            regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$",
            message = "Invalid PAN format (expected: ABCDE1234F)"
    )
    private String panNumber;

}
