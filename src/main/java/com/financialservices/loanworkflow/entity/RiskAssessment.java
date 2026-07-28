package com.financialservices.loanworkflow.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financialservices.loanworkflow.enums.RiskLevel;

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
@Table(name = "risk_assessments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskAssessment {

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
        name = "risk_score",
        nullable = false
    )
    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "risk_level",
        nullable = false,
        length = 20
    )
    private RiskLevel riskLevel;

    @Column(
        name = "debt_to_income_ratio",
        nullable = false,
        precision = 6,
        scale = 2
    )
    private BigDecimal debtToIncomeRatio;

    @Column(
        nullable = false,
        length = 500
    )
    private String reason;

    @Column(
        name = "assessed_at",
        nullable = false
    )
    private LocalDateTime assessedAt;
}