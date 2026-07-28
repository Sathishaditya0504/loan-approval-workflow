package com.financialservices.loanworkflow.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financialservices.loanworkflow.enums.DecisionType;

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
@Table(name = "loan_decisions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanDecision {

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

    @Enumerated(EnumType.STRING)
    @Column(
        nullable = false,
        length = 30
    )
    private DecisionType decision;

    @Column(
        name = "approved_amount",
        precision = 15,
        scale = 2
    )
    private BigDecimal approvedAmount;

    @Column(
        name = "interest_rate",
        precision = 6,
        scale = 2
    )
    private BigDecimal interestRate;

    @Column(
        name = "reason_code",
        nullable = false,
        length = 50
    )
    private String reasonCode;

    @Column(
        name = "reason_description",
        nullable = false,
        length = 500
    )
    private String reasonDescription;

    @Column(
        name = "decided_by",
        nullable = false,
        length = 100
    )
    private String decidedBy;

    @Column(
        name = "decided_at",
        nullable = false
    )
    private LocalDateTime decidedAt;
}