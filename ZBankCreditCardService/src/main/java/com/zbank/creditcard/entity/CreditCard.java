package com.zbank.creditcard.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_card")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cardNumber;

    private String cardType;

    private BigDecimal cardLimit;

    private String encryptedPin;

    private String temporaryPin;

    private Boolean firstLogin;

    private LocalDateTime issuedAt;

    private LocalDateTime firstLoginCompletedAt;

    @OneToOne
    @JoinColumn(name = "application_id")
    private CreditCardApplication application;
}
