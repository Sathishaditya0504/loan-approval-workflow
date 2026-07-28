package com.financialservices.loanworkflow.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.financialservices.loanworkflow.dto.DecisionResponse;
import com.financialservices.loanworkflow.dto.LoanApplicationRequest;
import com.financialservices.loanworkflow.dto.LoanApplicationResponse;
import com.financialservices.loanworkflow.dto.ManualDecisionRequest;
import com.financialservices.loanworkflow.dto.VerificationRequest;
import com.financialservices.loanworkflow.entity.AuditLog;
import com.financialservices.loanworkflow.enums.WorkflowStatus;

public interface LoanApplicationService {

    LoanApplicationResponse submitApplication(
            String idempotencyKey,
            LoanApplicationRequest request);

    LoanApplicationResponse getApplicationById(
            Long applicationId);

    Page<LoanApplicationResponse> getAllApplications(
            WorkflowStatus status,
            Pageable pageable);

    LoanApplicationResponse verifyApplication(
            Long applicationId,
            VerificationRequest request);

    DecisionResponse assessRiskAndDecide(
            Long applicationId);

    DecisionResponse completeManualDecision(
            Long applicationId,
            ManualDecisionRequest request);

    List<AuditLog> getAuditHistory(
            Long applicationId);
}