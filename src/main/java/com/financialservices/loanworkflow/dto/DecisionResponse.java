package com.financialservices.loanworkflow.dto;

import java.math.BigDecimal;

import com.financialservices.loanworkflow.enums.DecisionType;
import com.financialservices.loanworkflow.enums.RiskLevel;
import com.financialservices.loanworkflow.enums.WorkflowStatus;

public record DecisionResponse(

    Long applicationId,

    String applicationNumber,

    WorkflowStatus status,

    DecisionType decision,

    RiskLevel riskLevel,

    Integer riskScore,

    BigDecimal debtToIncomeRatio,

    BigDecimal approvedAmount,

    BigDecimal interestRate,

    String reasonCode,

    String reasonDescription

) {
}