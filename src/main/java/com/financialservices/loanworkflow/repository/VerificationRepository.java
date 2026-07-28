package com.financialservices.loanworkflow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.financialservices.loanworkflow.entity.Verification;

@Repository
public interface VerificationRepository
        extends JpaRepository<Verification, Long> {

    Optional<Verification> findByLoanApplicationId(
            Long loanApplicationId);

    boolean existsByLoanApplicationId(
            Long loanApplicationId);
}