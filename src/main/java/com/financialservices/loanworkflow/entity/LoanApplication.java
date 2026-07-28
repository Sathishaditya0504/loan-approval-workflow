package com.financialservices.loanworkflow.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.financialservices.loanworkflow.enums.WorkflowStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loan_applications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "application_number",
        nullable = false,
        unique = true,
        length = 40
    )
    private String applicationNumber;

    @Column(
        name = "idempotency_key",
        nullable = false,
        unique = true,
        length = 100
    )
    private String idempotencyKey;

    @Column(
        name = "applicant_name",
        nullable = false,
        length = 120
    )
    private String applicantName;

    @Column(
        nullable = false,
        length = 150
    )
    private String email;

    @Column(
        name = "annual_income",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal annualIncome;

    @Column(
        name = "existing_monthly_debt",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal existingMonthlyDebt;

    @Column(
        name = "requested_amount",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal requestedAmount;

    @Column(
        name = "loan_term_months",
        nullable = false
    )
    private Integer loanTermMonths;

    @Column(
        name = "credit_score",
        nullable = false
    )
    private Integer creditScore;

    @Column(
        nullable = false,
        length = 250
    )
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(
        nullable = false,
        length = 30
    )
    private WorkflowStatus status;

    @Version
    @Column(nullable = false)
    private Long version;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @Column(
        name = "updated_at",
        nullable = false
    )
    private LocalDateTime updatedAt;

    @PrePersist
    public void beforeInsert() {

        LocalDateTime currentTime = LocalDateTime.now();

        this.createdAt = currentTime;
        this.updatedAt = currentTime;

        if (this.status == null) {
            this.status = WorkflowStatus.SUBMITTED;
        }
    }

    @PreUpdate
    public void beforeUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
