package com.zbank.creditscore.repository;

import com.zbank.creditscore.entity.CustomerCreditScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerCreditScoreRepository extends JpaRepository<CustomerCreditScore, Long> {

    Optional<CustomerCreditScore> findByApplicationId(Long applicationId);
}
