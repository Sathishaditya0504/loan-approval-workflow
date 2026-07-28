package com.financialservices.loanworkflow.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoanApplicationRequest(

    @NotBlank(message = "Applicant name is required")
    @Size(
        max = 120,
        message = "Applicant name must not exceed 120 characters"
    )
    String applicantName,

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(
        max = 150,
        message = "Email must not exceed 150 characters"
    )
    String email,

    @NotNull(message = "Annual income is required")
    @DecimalMin(
        value = "1.00",
        message = "Annual income must be greater than zero"
    )
    BigDecimal annualIncome,

    @NotNull(message = "Existing monthly debt is required")
    @DecimalMin(
        value = "0.00",
        message = "Existing monthly debt cannot be negative"
    )
    BigDecimal existingMonthlyDebt,

    @NotNull(message = "Requested amount is required")
    @DecimalMin(
        value = "1000.00",
        message = "Requested amount must be at least 1000"
    )
    BigDecimal requestedAmount,

    @NotNull(message = "Loan term is required")
    @Min(
        value = 6,
        message = "Loan term must be at least 6 months"
    )
    @Max(
        value = 360,
        message = "Loan term cannot exceed 360 months"
    )
    Integer loanTermMonths,

    @NotNull(message = "Credit score is required")
    @Min(
        value = 300,
        message = "Credit score must be at least 300"
    )
    @Max(
        value = 900,
        message = "Credit score cannot exceed 900"
    )
    Integer creditScore,

    @NotBlank(message = "Loan purpose is required")
    @Size(
        max = 250,
        message = "Purpose must not exceed 250 characters"
    )
    String purpose

) {
}