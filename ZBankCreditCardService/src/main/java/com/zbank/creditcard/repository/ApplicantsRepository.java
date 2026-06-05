package com.zbank.creditcard.repository;

import com.zbank.creditcard.entity.Applicants;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicantsRepository extends JpaRepository<Applicants, Long> {

    boolean existsByEmail(String email);

    boolean existsByIdentityDocumentNumber(String identityDocumentNumber);
}
