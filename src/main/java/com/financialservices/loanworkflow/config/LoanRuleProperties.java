package com.financialservices.loanworkflow.config;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Configuration
@ConfigurationProperties(prefix = "loan.rules")
@Getter
@Setter
public class LoanRuleProperties {

    private Integer minimumCreditScore;

    private Integer automaticApprovalScore;

    private BigDecimal maximumDebtToIncomeRatio;

    private BigDecimal automaticApprovalLimit;

    private BigDecimal defaultInterestRate;
}