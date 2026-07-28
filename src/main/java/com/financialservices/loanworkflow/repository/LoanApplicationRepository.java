package com.financialservices.loanworkflow.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.financialservices.loanworkflow.entity.LoanApplication;
import com.financialservices.loanworkflow.enums.WorkflowStatus;

@Repository
public interface LoanApplicationRepository
        extends JpaRepository<LoanApplication, Long> {

    Optional<LoanApplication> findByApplicationNumber(
            String applicationNumber);

    Optional<LoanApplication> findByIdempotencyKey(
            String idempotencyKey);

    Page<LoanApplication> findByStatus(
            WorkflowStatus status,
            Pageable pageable);

    boolean existsByApplicationNumber(
            String applicationNumber);

    boolean existsByIdempotencyKey(
            String idempotencyKey);
}