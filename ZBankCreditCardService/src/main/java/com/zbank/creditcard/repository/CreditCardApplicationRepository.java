package com.zbank.creditcard.repository;

import com.zbank.creditcard.entity.CreditCardApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditCardApplicationRepository extends JpaRepository<CreditCardApplication, Long> {

    Optional<CreditCardApplication> findByApplicants_Id(Long applicantsId);

    Optional<CreditCardApplication> findByApplicants_Email(String email);

    Optional<CreditCardApplication> findByApplicants_IdentityDocumentNumber(String identityDocumentNumber);
}
