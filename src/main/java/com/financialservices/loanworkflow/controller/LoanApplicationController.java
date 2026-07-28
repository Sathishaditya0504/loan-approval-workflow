package com.financialservices.loanworkflow.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.financialservices.loanworkflow.dto.ApiResponse;
import com.financialservices.loanworkflow.dto.DecisionResponse;
import com.financialservices.loanworkflow.dto.LoanApplicationRequest;
import com.financialservices.loanworkflow.dto.LoanApplicationResponse;
import com.financialservices.loanworkflow.dto.ManualDecisionRequest;
import com.financialservices.loanworkflow.dto.VerificationRequest;
import com.financialservices.loanworkflow.entity.AuditLog;
import com.financialservices.loanworkflow.enums.WorkflowStatus;
import com.financialservices.loanworkflow.service.LoanApplicationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/loan-applications")
@RequiredArgsConstructor
@Validated
public class LoanApplicationController {

	private final LoanApplicationService loanApplicationService;

	@PostMapping
	public ResponseEntity<ApiResponse<LoanApplicationResponse>> submitApplication(

			@RequestHeader("Idempotency-Key") @NotBlank(message = "Idempotency key is required") String idempotencyKey,

			@Valid @RequestBody LoanApplicationRequest request) {

		LoanApplicationResponse response = loanApplicationService.submitApplication(idempotencyKey, request);

		return ResponseEntity.status(HttpStatus.CREATED)
				.body(ApiResponse.success("Loan application submitted", response));
	}

	@GetMapping("/{applicationId}")
	public ResponseEntity<ApiResponse<LoanApplicationResponse>> getApplicationById(

			@PathVariable Long applicationId) {

		LoanApplicationResponse response = loanApplicationService.getApplicationById(applicationId);

		return ResponseEntity.ok(ApiResponse.success("Loan application retrieved", response));
	}

	@GetMapping
	public ResponseEntity<ApiResponse<Page<LoanApplicationResponse>>> getAllApplications(

			@RequestParam(required = false) WorkflowStatus status,

			@RequestParam(defaultValue = "0") int page,

			@RequestParam(defaultValue = "20") int size) {

		int validPage = Math.max(page, 0);

		int validSize = Math.min(Math.max(size, 1), 100);

		Page<LoanApplicationResponse> response = loanApplicationService.getAllApplications(status,
				PageRequest.of(validPage, validSize));

		return ResponseEntity.ok(ApiResponse.success("Loan applications retrieved", response));
	}

	@PostMapping("/{applicationId}/verification")
	public ResponseEntity<ApiResponse<LoanApplicationResponse>> verifyApplication(

			@PathVariable Long applicationId,

			@Valid @RequestBody VerificationRequest request) {

		LoanApplicationResponse response = loanApplicationService.verifyApplication(applicationId, request);

		return ResponseEntity.ok(ApiResponse.success("Verification completed", response));
	}

	@PostMapping("/{applicationId}/risk-assessment")
	public ResponseEntity<ApiResponse<DecisionResponse>> assessRiskAndDecide(

			@PathVariable Long applicationId) {

		DecisionResponse response = loanApplicationService.assessRiskAndDecide(applicationId);

		return ResponseEntity.ok(ApiResponse.success("Risk assessment completed", response));
	}

	@PostMapping("/{applicationId}/manual-decision")
	public ResponseEntity<ApiResponse<DecisionResponse>> completeManualDecision(

			@PathVariable Long applicationId,

			@Valid @RequestBody ManualDecisionRequest request) {

		DecisionResponse response = loanApplicationService.completeManualDecision(applicationId, request);

		return ResponseEntity.ok(ApiResponse.success("Manual decision completed", response));
	}

	@GetMapping("/{applicationId}/audit-logs")
	public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditHistory(

			@PathVariable Long applicationId) {

		List<AuditLog> response = loanApplicationService.getAuditHistory(applicationId);

		return ResponseEntity.ok(ApiResponse.success("Audit history retrieved", response));
	}
}