# Loan Approval Workflow System

A Spring Boot REST API designed to process loan applications through verification, risk assessment, automatic decision-making, and manual review stages.

## Project Information

- Project: Loan Approval Workflow System
- Language: Java 21
- Framework: Spring Boot 4.1.0
- Build Tool: Maven
- Packaging: JAR
- Database: H2
- Base Package: `com.financialservices.loanworkflow`

## Technologies Used

- Java 21
- Spring Boot 4.1.0
- Spring Web MVC
- Spring Data JPA
- Hibernate
- H2 Database
- Flyway Database Migration
- Bean Validation
- ModelMapper
- Lombok
- Springdoc OpenAPI
- Swagger UI
- JUnit 5
- MockMvc
- Maven

## Features

- Loan application submission
- Loan application retrieval
- Application filtering
- Bean validation
- Idempotency key handling
- Applicant verification
- Risk-score calculation
- Debt-to-income ratio calculation
- Threshold-based decision-making
- Automatic approval and rejection
- Manual review processing
- Manual approval and rejection
- Workflow state validation
- Optimistic locking
- Audit logging
- Decision outcome storage
- Global exception handling
- Standard API responses
- Swagger/OpenAPI documentation
- Flyway database migration
- Unit and integration testing

## Loan Workflow

```text
SUBMITTED
    |
    v
VERIFIED
    |
    v
RISK_ASSESSMENT
    |
    +-------------------+-------------------+
    |                   |                   |
    v                   v                   v
APPROVED            REJECTED          MANUAL_REVIEW
                                            |
                                  +---------+---------+
                                  |                   |
                                  v                   v
                              APPROVED            REJECTED
```

## Project Structure

```text
src/main/java/com/financialservices/loanworkflow
|
|-- config
|-- controller
|-- dto
|-- entity
|-- enums
|-- exception
|-- repository
|-- service
|   |-- impl
|-- workflow
|-- LoanApprovalWorkflowApplication.java
```

## Running the Application

### Using Eclipse

1. Right-click the project.
2. Select `Run As`.
3. Select `Spring Boot App`.

### Using Maven

```bash
mvnw.cmd spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

## Swagger UI

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON documentation is available at:

```text
http://localhost:8080/v3/api-docs
```

## H2 Database Console

H2 Console is available at:

```text
http://localhost:8080/h2-console
```

Use the following connection details:

```text
Driver Class: org.h2.Driver
JDBC URL: jdbc:h2:mem:loandb
Username: sa
Password:
```

The password should be left empty.

Because this project uses an in-memory H2 database, stored application data is deleted whenever the application is restarted. Flyway recreates the required database tables during startup.

## Main API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/loan-applications` | Submit a loan application |
| GET | `/api/v1/loan-applications` | Retrieve all loan applications |
| GET | `/api/v1/loan-applications/{applicationId}` | Retrieve an application by ID |
| POST | `/api/v1/loan-applications/{applicationId}/verification` | Complete verification |
| POST | `/api/v1/loan-applications/{applicationId}/risk-assessment` | Perform risk assessment |
| POST | `/api/v1/loan-applications/{applicationId}/manual-decision` | Complete a manual decision |
| GET | `/api/v1/loan-applications/{applicationId}/audit-logs` | Retrieve audit history |

## Submit Loan Application

### Request

```http
POST /api/v1/loan-applications
Content-Type: application/json
Idempotency-Key: unique-request-key-001
```

```json
{
  "applicantName": "Sathish Kumar",
  "email": "sathish@example.com",
  "annualIncome": 1200000,
  "existingMonthlyDebt": 10000,
  "requestedAmount": 500000,
  "loanTermMonths": 60,
  "creditScore": 800,
  "purpose": "Home improvement"
}
```

The `Idempotency-Key` header prevents duplicate loan applications when the same request is submitted multiple times.

## Complete Verification

### Request

```http
POST /api/v1/loan-applications/1/verification
Content-Type: application/json
```

```json
{
  "identityVerified": true,
  "incomeVerified": true,
  "employmentVerified": true,
  "addressVerified": true,
  "verifiedBy": "OFFICER-01",
  "remarks": "All documents verified"
}
```

## Perform Risk Assessment

```http
POST /api/v1/loan-applications/1/risk-assessment
```

The system calculates:

- Debt-to-income ratio
- Risk score
- Risk level
- Approval eligibility
- Approved amount
- Applicable interest rate

The outcome can be:

- `APPROVED`
- `REJECTED`
- `MANUAL_REVIEW`

## Manual Decision

```http
POST /api/v1/loan-applications/1/manual-decision
Content-Type: application/json
```

```json
{
  "decision": "APPROVED",
  "approvedAmount": 350000,
  "interestRate": 9.25,
  "decidedBy": "MANAGER-01",
  "reasonDescription": "Approved after manual document review"
}
```

## Audit History

```http
GET /api/v1/loan-applications/1/audit-logs
```

Audit logs record:

- Application submission
- Verification completion
- Risk assessment
- Automatic decision
- Manual decision
- Previous workflow status
- New workflow status
- Actor details
- Event timestamp

## Database Tables

The project contains the following main tables:

```text
LOAN_APPLICATIONS
VERIFICATIONS
RISK_ASSESSMENTS
LOAN_DECISIONS
AUDIT_LOGS
flyway_schema_history
```

Example H2 queries:

```sql
SELECT * FROM LOAN_APPLICATIONS;

SELECT * FROM VERIFICATIONS;

SELECT * FROM RISK_ASSESSMENTS;

SELECT * FROM LOAN_DECISIONS;

SELECT * FROM AUDIT_LOGS ORDER BY CREATED_AT;

SELECT * FROM "flyway_schema_history";
```

## Database Migration

Flyway manages the database schema.

Migration scripts are located under:

```text
src/main/resources/db/migration
```

Initial migration:

```text
V1__create_loan_workflow_schema.sql
```

## Exception Handling

The application handles:

- Resource not found errors
- Duplicate resource errors
- Invalid workflow transitions
- Business rule violations
- Bean validation errors
- Missing request headers
- Optimistic locking conflicts
- Unexpected application errors

All API responses use a standard response structure containing:

```text
success
message
data
timestamp
```

## Testing

Run all tests using:

```bash
mvnw.cmd clean test
```

Implemented tests:

- Workflow state machine unit tests
- Full loan workflow integration test
- Application submission test
- Verification workflow test
- Automatic approval test
- Audit history test

Expected result:

```text
Tests run: 5
Failures: 0
Errors: 0
BUILD SUCCESS
```

## Tested Scenarios

- Automatic loan approval
- Automatic loan rejection
- Manual review and approval
- Idempotent application submission
- Duplicate verification prevention
- Workflow state validation
- Audit-history retrieval
- Flyway migration validation
- H2 database verification
- Swagger API verification

## Current Project Status

The core development, API implementation, documentation, database migration, and testing activities have been completed.

```text
Project Completion: 95%
```

## Author

** Sathishkumar A T **