package com.financialservices.loanworkflow.workflow;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.financialservices.loanworkflow.enums.WorkflowStatus;
import com.financialservices.loanworkflow.exception.InvalidWorkflowTransitionException;

class LoanStateMachineTest {

    private LoanStateMachine loanStateMachine;

    @BeforeEach
    void setUp() {

        loanStateMachine =
                new LoanStateMachine();
    }

    @Test
    void shouldAllowSubmittedToVerifiedTransition() {

        assertDoesNotThrow(() ->
                loanStateMachine.validateTransition(
                        WorkflowStatus.SUBMITTED,
                        WorkflowStatus.VERIFIED
                )
        );
    }

    @Test
    void shouldAllowRiskAssessmentToApprovedTransition() {

        assertDoesNotThrow(() ->
                loanStateMachine.validateTransition(
                        WorkflowStatus.RISK_ASSESSMENT,
                        WorkflowStatus.APPROVED
                )
        );
    }

    @Test
    void shouldRejectSubmittedToApprovedTransition() {

        assertThrows(
                InvalidWorkflowTransitionException.class,
                () ->
                    loanStateMachine.validateTransition(
                            WorkflowStatus.SUBMITTED,
                            WorkflowStatus.APPROVED
                    )
        );
    }

    @Test
    void shouldRejectTransitionFromApprovedStatus() {

        assertThrows(
                InvalidWorkflowTransitionException.class,
                () ->
                    loanStateMachine.validateTransition(
                            WorkflowStatus.APPROVED,
                            WorkflowStatus.REJECTED
                    )
        );
    }
}