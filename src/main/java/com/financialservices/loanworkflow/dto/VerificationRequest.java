package com.financialservices.loanworkflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VerificationRequest(

    @NotNull(message = "Identity verification status is required")
    Boolean identityVerified,

    @NotNull(message = "Income verification status is required")
    Boolean incomeVerified,

    @NotNull(message = "Employment verification status is required")
    Boolean employmentVerified,

    @Size(
        max = 500,
        message = "Remarks must not exceed 500 characters"
    )
    String remarks,

    @NotBlank(message = "Verifier name is required")
    @Size(
        max = 100,
        message = "Verifier name must not exceed 100 characters"
    )
    String verifiedBy

) {
}