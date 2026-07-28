package com.financialservices.loanworkflow;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LoanWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCompleteAutomaticApprovalWorkflow() throws Exception {

        String applicationRequest = """
            {
              "applicantName": "Integration Test User",
              "email": "integration@example.com",
              "annualIncome": 1200000,
              "existingMonthlyDebt": 10000,
              "requestedAmount": 500000,
              "loanTermMonths": 60,
              "creditScore": 800,
              "purpose": "Home improvement"
            }
            """;

        mockMvc.perform(post("/api/v1/loan-applications")
                .header("Idempotency-Key", "integration-test-key-001")
                .contentType(MediaType.APPLICATION_JSON)
                .content(applicationRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));

        String verificationRequest = """
        	    {
        	      "identityVerified": true,
        	      "incomeVerified": true,
        	      "employmentVerified": true,
        	      "addressVerified": true,
        	      "verifiedBy": "OFFICER-01",
        	      "remarks": "All documents verified"
        	    }
        	    """;
        
        mockMvc.perform(post("/api/v1/loan-applications/1/verification")
                .contentType(MediaType.APPLICATION_JSON)
                .content(verificationRequest))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("VERIFIED"));

        mockMvc.perform(post("/api/v1/loan-applications/1/risk-assessment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.decision").value("APPROVED"))
                .andExpect(jsonPath("$.data.riskLevel").value("LOW"));

        mockMvc.perform(get("/api/v1/loan-applications/1/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(4));
    }
}