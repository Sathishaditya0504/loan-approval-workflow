package com.financialservices.loanworkflow.workflow;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.financialservices.loanworkflow.enums.WorkflowStatus;
import com.financialservices.loanworkflow.exception.InvalidWorkflowTransitionException;

@Component
public class LoanStateMachine {

    private static final Map<WorkflowStatus, Set<WorkflowStatus>>
            ALLOWED_TRANSITIONS = Map.of(

        WorkflowStatus.SUBMITTED,
        Set.of(
            WorkflowStatus.VERIFIED,
            WorkflowStatus.REJECTED
        ),

        WorkflowStatus.VERIFIED,
        Set.of(
            WorkflowStatus.RISK_ASSESSMENT,
            WorkflowStatus.REJECTED
        ),

        WorkflowStatus.RISK_ASSESSMENT,
        Set.of(
            WorkflowStatus.APPROVED,
            WorkflowStatus.REJECTED,
            WorkflowStatus.MANUAL_REVIEW
        ),

        WorkflowStatus.MANUAL_REVIEW,
        Set.of(
            WorkflowStatus.APPROVED,
            WorkflowStatus.REJECTED
        ),

        WorkflowStatus.APPROVED,
        Set.of(),

        WorkflowStatus.REJECTED,
        Set.of()
    );

    public boolean canTransition(
            WorkflowStatus currentStatus,
            WorkflowStatus newStatus) {

        return ALLOWED_TRANSITIONS
                .getOrDefault(currentStatus, Set.of())
                .contains(newStatus);
    }

    public void validateTransition(
            WorkflowStatus currentStatus,
            WorkflowStatus newStatus) {

        if (!canTransition(currentStatus, newStatus)) {

            throw new InvalidWorkflowTransitionException(
                "Transition from "
                + currentStatus
                + " to "
                + newStatus
                + " is not allowed"
            );
        }
    }
}