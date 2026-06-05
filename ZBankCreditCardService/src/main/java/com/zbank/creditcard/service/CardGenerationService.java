package com.zbank.creditcard.service;

import com.zbank.creditcard.repository.CreditCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class CardGenerationService {

    private final CreditCardRepository creditCardRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();

    public String generateUniqueCardNumber() {
        String cardNumber;
        do {
            // Generate 16-digit number starting with 4 (Visa-like)
            cardNumber = "4" + String.format("%015d", random.nextLong(1_000_000_000_000_000L));
        } while (creditCardRepository.findByCardNumber(cardNumber).isPresent());
        return cardNumber;
    }

    public GeneratedPin generatePin() {
        String pin = String.format("%04d", random.nextInt(10000));
        return new GeneratedPin(pin, passwordEncoder.encode(pin));
    }

    public record GeneratedPin(String plainPin, String encodedPin) {}
}
