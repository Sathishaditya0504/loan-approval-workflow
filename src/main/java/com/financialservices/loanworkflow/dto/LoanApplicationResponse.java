package com.financialservices.loanworkflow.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financialservices.loanworkflow.enums.WorkflowStatus;

public record LoanApplicationResponse(

    Long id,

    String applicationNumber,

    String applicantName,

    String email,

    BigDecimal annualIncome,

    BigDecimal existingMonthlyDebt,

    BigDecimal requestedAmount,

    Integer loanTermMonths,

    Integer creditScore,

    String purpose,

    WorkflowStatus status,

    Long version,

    LocalDateTime createdAt,

    LocalDateTime updatedAt

) {

    public boolean isCompleted() {
        return status == WorkflowStatus.APPROVED
                || status == WorkflowStatus.REJECTED;
    }
}