package com.financialservices.loanworkflow.exception;

public class InvalidWorkflowTransitionException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidWorkflowTransitionException(
            String message) {

        super(message);
    }
}