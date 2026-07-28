package com.financialservices.loanworkflow.dto;

import java.math.BigDecimal;

import com.financialservices.loanworkflow.enums.DecisionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ManualDecisionRequest(

    @NotNull(message = "Decision is required")
    DecisionType decision,

    @DecimalMin(
        value = "0.00",
        message = "Approved amount cannot be negative"
    )
    BigDecimal approvedAmount,

    @DecimalMin(
        value = "0.00",
        message = "Interest rate cannot be negative"
    )
    BigDecimal interestRate,

    @NotBlank(message = "Decision reason is required")
    @Size(
        max = 500,
        message = "Decision reason must not exceed 500 characters"
    )
    String reason,

    @NotBlank(message = "Decision maker is required")
    @Size(
        max = 100,
        message = "Decision maker must not exceed 100 characters"
    )
    String decidedBy

) {
}