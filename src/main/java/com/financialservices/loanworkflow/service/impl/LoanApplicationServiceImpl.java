package com.financialservices.loanworkflow.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.financialservices.loanworkflow.config.LoanRuleProperties;
import com.financialservices.loanworkflow.dto.DecisionResponse;
import com.financialservices.loanworkflow.dto.LoanApplicationRequest;
import com.financialservices.loanworkflow.dto.LoanApplicationResponse;
import com.financialservices.loanworkflow.dto.ManualDecisionRequest;
import com.financialservices.loanworkflow.dto.VerificationRequest;
import com.financialservices.loanworkflow.entity.AuditLog;
import com.financialservices.loanworkflow.entity.LoanApplication;
import com.financialservices.loanworkflow.entity.LoanDecision;
import com.financialservices.loanworkflow.entity.RiskAssessment;
import com.financialservices.loanworkflow.entity.Verification;
import com.financialservices.loanworkflow.enums.DecisionType;
import com.financialservices.loanworkflow.enums.RiskLevel;
import com.financialservices.loanworkflow.enums.VerificationResult;
import com.financialservices.loanworkflow.enums.WorkflowStatus;
import com.financialservices.loanworkflow.exception.BusinessRuleException;
import com.financialservices.loanworkflow.exception.DuplicateResourceException;
import com.financialservices.loanworkflow.exception.ResourceNotFoundException;
import com.financialservices.loanworkflow.repository.LoanApplicationRepository;
import com.financialservices.loanworkflow.repository.LoanDecisionRepository;
import com.financialservices.loanworkflow.repository.RiskAssessmentRepository;
import com.financialservices.loanworkflow.repository.VerificationRepository;
import com.financialservices.loanworkflow.service.AuditService;
import com.financialservices.loanworkflow.service.LoanApplicationService;
import com.financialservices.loanworkflow.workflow.LoanStateMachine;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanApplicationServiceImpl implements LoanApplicationService {

	private final LoanApplicationRepository loanApplicationRepository;

	private final VerificationRepository verificationRepository;

	private final RiskAssessmentRepository riskAssessmentRepository;

	private final LoanDecisionRepository loanDecisionRepository;

	private final AuditService auditService;

	private final LoanStateMachine loanStateMachine;

	private final LoanRuleProperties loanRuleProperties;

	/*
	 * Submit a new loan application. Repeated idempotency keys return the existing
	 * application.
	 */
	@Override
	@Transactional
	public LoanApplicationResponse submitApplication(String idempotencyKey, LoanApplicationRequest request) {

		if (idempotencyKey == null || idempotencyKey.isBlank()) {

			throw new BusinessRuleException("Idempotency key is required");
		}

		return loanApplicationRepository.findByIdempotencyKey(idempotencyKey).map(this::convertToResponse)
				.orElseGet(() -> createNewApplication(idempotencyKey, request));
	}

	private LoanApplicationResponse createNewApplication(String idempotencyKey, LoanApplicationRequest request) {

		LoanApplication loanApplication = LoanApplication.builder().applicationNumber(generateApplicationNumber())
				.idempotencyKey(idempotencyKey).applicantName(request.applicantName()).email(request.email())
				.annualIncome(request.annualIncome()).existingMonthlyDebt(request.existingMonthlyDebt())
				.requestedAmount(request.requestedAmount()).loanTermMonths(request.loanTermMonths())
				.creditScore(request.creditScore()).purpose(request.purpose()).status(WorkflowStatus.SUBMITTED).build();

		LoanApplication savedApplication = loanApplicationRepository.save(loanApplication);

		auditService.record(savedApplication.getId(), "APPLICATION_SUBMITTED", null, WorkflowStatus.SUBMITTED,
				"CUSTOMER", "Loan application submitted successfully");

		return convertToResponse(savedApplication);
	}

	/*
	 * Retrieve an application by its database ID.
	 */
	@Override
	public LoanApplicationResponse getApplicationById(Long applicationId) {

		LoanApplication loanApplication = findApplication(applicationId);

		return convertToResponse(loanApplication);
	}

	/*
	 * Retrieve all applications with optional status filtering.
	 */
	@Override
	public Page<LoanApplicationResponse> getAllApplications(WorkflowStatus status, Pageable pageable) {

		Page<LoanApplication> applications;

		if (status == null) {

			applications = loanApplicationRepository.findAll(pageable);

		} else {

			applications = loanApplicationRepository.findByStatus(status, pageable);
		}

		return applications.map(this::convertToResponse);
	}

	/*
	 * Complete the verification stage.
	 */
	@Override
	@Transactional
	public LoanApplicationResponse verifyApplication(Long applicationId, VerificationRequest request) {

		LoanApplication loanApplication = findApplication(applicationId);

		if (verificationRepository.existsByLoanApplicationId(applicationId)) {

			throw new DuplicateResourceException(
					"Verification has already been completed " + "for application ID: " + applicationId);
		}

		boolean verificationPassed = Boolean.TRUE.equals(request.identityVerified())
				&& Boolean.TRUE.equals(request.incomeVerified()) && Boolean.TRUE.equals(request.employmentVerified());

		VerificationResult verificationResult = verificationPassed ? VerificationResult.PASSED
				: VerificationResult.FAILED;

		WorkflowStatus targetStatus = verificationPassed ? WorkflowStatus.VERIFIED : WorkflowStatus.REJECTED;

		loanStateMachine.validateTransition(loanApplication.getStatus(), targetStatus);

		Verification verification = Verification.builder().loanApplication(loanApplication)
				.identityVerified(request.identityVerified()).incomeVerified(request.incomeVerified())
				.employmentVerified(request.employmentVerified()).result(verificationResult).remarks(request.remarks())
				.verifiedBy(request.verifiedBy()).verifiedAt(LocalDateTime.now()).build();

		verificationRepository.save(verification);

		changeStatus(loanApplication, targetStatus, "VERIFICATION_COMPLETED", request.verifiedBy(),
				verificationPassed ? "All verification checks passed" : "One or more verification checks failed");

		return convertToResponse(loanApplication);
	}

	/*
	 * Calculate risk and make an automatic decision.
	 */
	@Override
	@Transactional
	public DecisionResponse assessRiskAndDecide(Long applicationId) {

		LoanApplication loanApplication = findApplication(applicationId);

		if (riskAssessmentRepository.existsByLoanApplicationId(applicationId)) {

			throw new DuplicateResourceException(
					"Risk assessment has already been completed " + "for application ID: " + applicationId);
		}

		loanStateMachine.validateTransition(loanApplication.getStatus(), WorkflowStatus.RISK_ASSESSMENT);

		changeStatus(loanApplication, WorkflowStatus.RISK_ASSESSMENT, "RISK_ASSESSMENT_STARTED", "SYSTEM",
				"Automated risk assessment started");

		BigDecimal debtToIncomeRatio = calculateDebtToIncomeRatio(loanApplication);

		int riskScore = calculateRiskScore(loanApplication, debtToIncomeRatio);

		RiskLevel riskLevel = determineRiskLevel(riskScore);

		RiskAssessment riskAssessment = RiskAssessment.builder().loanApplication(loanApplication).riskScore(riskScore)
				.riskLevel(riskLevel).debtToIncomeRatio(debtToIncomeRatio)
				.reason("Calculated using credit score, " + "debt-to-income ratio and " + "requested amount")
				.assessedAt(LocalDateTime.now()).build();

		riskAssessmentRepository.save(riskAssessment);

		LoanDecision loanDecision = createAutomaticDecision(loanApplication, riskAssessment);

		return convertToDecisionResponse(loanApplication, riskAssessment, loanDecision);
	}

	/*
	 * Complete a manually reviewed application.
	 */
	@Override
	@Transactional
	public DecisionResponse completeManualDecision(Long applicationId, ManualDecisionRequest request) {

		LoanApplication loanApplication = findApplication(applicationId);

		if (request.decision() == DecisionType.MANUAL_REVIEW) {

			throw new BusinessRuleException("Manual reviewer must approve or reject " + "the application");
		}

		if (request.decision() == DecisionType.APPROVED) {

			if (request.approvedAmount() == null) {

				throw new BusinessRuleException("Approved amount is required " + "for an approval decision");
			}

			if (request.interestRate() == null) {

				throw new BusinessRuleException("Interest rate is required " + "for an approval decision");
			}
		}

		WorkflowStatus targetStatus = WorkflowStatus.valueOf(request.decision().name());

		loanStateMachine.validateTransition(loanApplication.getStatus(), targetStatus);

		RiskAssessment riskAssessment = riskAssessmentRepository.findByLoanApplicationId(applicationId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Risk assessment not found " + "for application ID: " + applicationId));

		LoanDecision loanDecision = loanDecisionRepository.findByLoanApplicationId(applicationId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Loan decision not found " + "for application ID: " + applicationId));

		loanDecision.setDecision(request.decision());

		if (request.decision() == DecisionType.APPROVED) {

			loanDecision.setApprovedAmount(request.approvedAmount());

			loanDecision.setInterestRate(request.interestRate());

		} else {

			loanDecision.setApprovedAmount(null);
			loanDecision.setInterestRate(null);
		}

		loanDecision.setReasonCode("MANUAL_DECISION");

		loanDecision.setReasonDescription(request.reason());

		loanDecision.setDecidedBy(request.decidedBy());

		loanDecision.setDecidedAt(LocalDateTime.now());

		loanDecisionRepository.save(loanDecision);

		changeStatus(loanApplication, targetStatus, "MANUAL_DECISION_COMPLETED", request.decidedBy(), request.reason());

		return convertToDecisionResponse(loanApplication, riskAssessment, loanDecision);
	}

	/*
	 * Retrieve the audit history for an application.
	 */
	@Override
	public List<AuditLog> getAuditHistory(Long applicationId) {

		findApplication(applicationId);

		return auditService.getHistory(applicationId);
	}

	private LoanApplication findApplication(Long applicationId) {

		return loanApplicationRepository.findById(applicationId).orElseThrow(
				() -> new ResourceNotFoundException("Loan application not found " + "with ID: " + applicationId));
	}

	private String generateApplicationNumber() {

		String randomValue = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

		return "LN-" + randomValue;
	}

	private BigDecimal calculateDebtToIncomeRatio(LoanApplication loanApplication) {

		BigDecimal monthlyIncome = loanApplication.getAnnualIncome().divide(BigDecimal.valueOf(12), 4,
				RoundingMode.HALF_UP);

		return loanApplication.getExistingMonthlyDebt().multiply(BigDecimal.valueOf(100)).divide(monthlyIncome, 2,
				RoundingMode.HALF_UP);
	}

	private int calculateRiskScore(LoanApplication loanApplication, BigDecimal debtToIncomeRatio) {

		int riskScore = 100 - Math.max(0, loanApplication.getCreditScore() - 300) / 8;

		if (debtToIncomeRatio.compareTo(BigDecimal.valueOf(30)) > 0) {

			riskScore += 20;
		}

		if (loanApplication.getRequestedAmount().compareTo(loanApplication.getAnnualIncome()) > 0) {

			riskScore += 15;
		}

		return Math.max(0, Math.min(100, riskScore));
	}

	private RiskLevel determineRiskLevel(int riskScore) {

		if (riskScore >= 70) {
			return RiskLevel.HIGH;
		}

		if (riskScore >= 40) {
			return RiskLevel.MEDIUM;
		}

		return RiskLevel.LOW;
	}

	private LoanDecision createAutomaticDecision(LoanApplication loanApplication, RiskAssessment riskAssessment) {

		DecisionType decisionType;
		String reasonCode;
		String reasonDescription;

		BigDecimal approvedAmount = null;
		BigDecimal interestRate = null;

		boolean rejectionRuleFailed = loanApplication.getCreditScore() < loanRuleProperties.getMinimumCreditScore()
				|| riskAssessment.getDebtToIncomeRatio()
						.compareTo(loanRuleProperties.getMaximumDebtToIncomeRatio()) > 0;

		boolean automaticApprovalEligible = loanApplication.getCreditScore() >= loanRuleProperties
				.getAutomaticApprovalScore()
				&& loanApplication.getRequestedAmount().compareTo(loanRuleProperties.getAutomaticApprovalLimit()) <= 0
				&& riskAssessment.getRiskLevel() == RiskLevel.LOW;

		if (rejectionRuleFailed) {

			decisionType = DecisionType.REJECTED;
			reasonCode = "RISK_THRESHOLD_FAILED";
			reasonDescription = "Credit score or debt-to-income " + "rule failed";

		} else if (automaticApprovalEligible) {

			decisionType = DecisionType.APPROVED;
			reasonCode = "AUTO_APPROVED";
			reasonDescription = "All automatic approval rules passed";

			approvedAmount = loanApplication.getRequestedAmount();

			interestRate = loanRuleProperties.getDefaultInterestRate();

		} else {

			decisionType = DecisionType.MANUAL_REVIEW;

			reasonCode = "MANUAL_REVIEW_REQUIRED";

			reasonDescription = "Application requires manual review";
		}

		WorkflowStatus targetStatus = WorkflowStatus.valueOf(decisionType.name());

		loanStateMachine.validateTransition(loanApplication.getStatus(), targetStatus);

		LoanDecision loanDecision = LoanDecision.builder().loanApplication(loanApplication).decision(decisionType)
				.approvedAmount(approvedAmount).interestRate(interestRate).reasonCode(reasonCode)
				.reasonDescription(reasonDescription).decidedBy("SYSTEM").decidedAt(LocalDateTime.now()).build();

		loanDecisionRepository.save(loanDecision);

		changeStatus(loanApplication, targetStatus, "AUTOMATIC_DECISION_COMPLETED", "SYSTEM", reasonDescription);

		return loanDecision;
	}

	private void changeStatus(LoanApplication loanApplication, WorkflowStatus newStatus, String eventType, String actor,
			String details) {

		WorkflowStatus previousStatus = loanApplication.getStatus();

		loanApplication.setStatus(newStatus);

		loanApplicationRepository.saveAndFlush(loanApplication);

		auditService.record(loanApplication.getId(), eventType, previousStatus, newStatus, actor, details);
	}

	private LoanApplicationResponse convertToResponse(LoanApplication loanApplication) {

		return new LoanApplicationResponse(loanApplication.getId(), loanApplication.getApplicationNumber(),
				loanApplication.getApplicantName(), loanApplication.getEmail(), loanApplication.getAnnualIncome(),
				loanApplication.getExistingMonthlyDebt(), loanApplication.getRequestedAmount(),
				loanApplication.getLoanTermMonths(), loanApplication.getCreditScore(), loanApplication.getPurpose(),
				loanApplication.getStatus(), loanApplication.getVersion(), loanApplication.getCreatedAt(),
				loanApplication.getUpdatedAt());
	}

	private DecisionResponse convertToDecisionResponse(LoanApplication loanApplication, RiskAssessment riskAssessment,
			LoanDecision loanDecision) {

		return new DecisionResponse(loanApplication.getId(), loanApplication.getApplicationNumber(),
				loanApplication.getStatus(), loanDecision.getDecision(), riskAssessment.getRiskLevel(),
				riskAssessment.getRiskScore(), riskAssessment.getDebtToIncomeRatio(), loanDecision.getApprovedAmount(),
				loanDecision.getInterestRate(), loanDecision.getReasonCode(), loanDecision.getReasonDescription());
	}
}