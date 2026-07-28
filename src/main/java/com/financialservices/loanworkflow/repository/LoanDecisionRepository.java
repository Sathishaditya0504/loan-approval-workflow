package com.financialservices.loanworkflow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.financialservices.loanworkflow.entity.LoanDecision;

@Repository
public interface LoanDecisionRepository
        extends JpaRepository<LoanDecision, Long> {

    Optional<LoanDecision> findByLoanApplicationId(
            Long loanApplicationId);

    boolean existsByLoanApplicationId(
            Long loanApplicationId);
}