package com.zbank.creditscore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_credit_score")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerCreditScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private Long applicationId;

    private String firstName;
    private String lastName;
    private String email;
    private String identityDocumentNumber;
    private BigDecimal annualSalary;
    private Integer existingCreditCards;
    private Integer creditScore;
    private String evaluationStatus;
    private String scoreSource;
    private LocalDateTime calculatedAt;
}
