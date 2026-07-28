package com.financialservices.loanworkflow.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.financialservices.loanworkflow.entity.RiskAssessment;

@Repository
public interface RiskAssessmentRepository
        extends JpaRepository<RiskAssessment, Long> {

    Optional<RiskAssessment> findByLoanApplicationId(
            Long loanApplicationId);

    boolean existsByLoanApplicationId(
            Long loanApplicationId);
}