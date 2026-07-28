package com.financialservices.loanworkflow.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.financialservices.loanworkflow.entity.AuditLog;
import com.financialservices.loanworkflow.enums.WorkflowStatus;
import com.financialservices.loanworkflow.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void record(
            Long loanApplicationId,
            String eventType,
            WorkflowStatus previousStatus,
            WorkflowStatus newStatus,
            String actor,
            String details) {

        AuditLog auditLog = AuditLog.builder()
                .loanApplicationId(loanApplicationId)
                .eventType(eventType)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .actor(actor)
                .details(details)
                .createdAt(LocalDateTime.now())
                .build();

        auditLogRepository.save(auditLog);
    }

    public List<AuditLog> getHistory(
            Long loanApplicationId) {

        return auditLogRepository
                .findByLoanApplicationIdOrderByCreatedAtAsc(
                        loanApplicationId
                );
    }
}