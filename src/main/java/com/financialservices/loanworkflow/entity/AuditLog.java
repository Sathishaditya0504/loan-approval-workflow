package com.financialservices.loanworkflow.entity;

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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "loan_application_id",
        nullable = false
    )
    private Long loanApplicationId;

    @Column(
        name = "event_type",
        nullable = false,
        length = 60
    )
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "previous_status",
        length = 30
    )
    private WorkflowStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "new_status",
        nullable = false,
        length = 30
    )
    private WorkflowStatus newStatus;

    @Column(
        nullable = false,
        length = 100
    )
    private String actor;

    @Column(
        nullable = false,
        length = 500
    )
    private String details;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    public void beforeInsert() {

        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}