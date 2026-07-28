package com.financialservices.loanworkflow.entity;

import java.time.LocalDateTime;

import com.financialservices.loanworkflow.enums.VerificationResult;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "verifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Verification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "loan_application_id",
        nullable = false,
        unique = true
    )
    private LoanApplication loanApplication;

    @Column(
        name = "identity_verified",
        nullable = false
    )
    private Boolean identityVerified;

    @Column(
        name = "income_verified",
        nullable = false
    )
    private Boolean incomeVerified;

    @Column(
        name = "employment_verified",
        nullable = false
    )
    private Boolean employmentVerified;

    @Enumerated(EnumType.STRING)
    @Column(
        nullable = false,
        length = 20
    )
    private VerificationResult result;

    @Column(length = 500)
    private String remarks;

    @Column(
        name = "verified_by",
        nullable = false,
        length = 100
    )
    private String verifiedBy;

    @Column(
        name = "verified_at",
        nullable = false
    )
    private LocalDateTime verifiedAt;
}
