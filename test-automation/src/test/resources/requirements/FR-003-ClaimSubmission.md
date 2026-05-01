# FR-003: Claim Submission

| Field          | Value                              |
|----------------|------------------------------------|
| **Requirement ID** | FR-003                         |
| **Title**      | Insurance Claim Submission & Tracking |
| **Module**     | Claims Management                   |
| **Priority**   | Critical                            |
| **Status**     | Approved                            |
| **Version**    | 2.4                                 |
| **Author**     | Kemper Insurance Business Analyst Team |
| **Last Updated** | 2024-01-20                        |

---

## Description

The Kemper Insurance portal must provide a guided, multi-step claim submission wizard that allows agents and customers to report covered loss events and submit supporting documentation. The system must validate all inputs, generate unique claim identifiers, and initiate the claims adjuster assignment workflow upon successful submission.

---

## Claim Types Supported

| Claim Type | Sub-Types                                                         |
|------------|-------------------------------------------------------------------|
| Auto       | Collision, Comprehensive, Liability, Uninsured Motorist, Glass   |
| Home       | Fire, Water Damage, Theft, Vandalism, Wind/Hail, Liability        |
| Life       | Death Benefit, Accelerated Benefit                               |
| Commercial | Property Damage, Business Interruption, General Liability         |

---

## Claim Submission Workflow (4-Step Wizard)

```
Step 1: Policy & Claimant Information
    → Select associated policy
    → Enter claimant contact details
    → Select claim type and sub-type
    
Step 2: Incident Details
    → Date and time of loss
    → Incident location (address)
    → Description of loss event
    → Estimated damage amount
    → Police report information (if applicable)
    → Third-party involvement (if applicable)
    
Step 3: Supporting Documents
    → Upload photos, police reports, repair estimates
    → Add document type and description for each attachment
    
Step 4: Review & Submit
    → Read-only summary of all entered information
    → Certify accuracy checkbox (required)
    → Terms acknowledgment checkbox (required)
    → Submit Claim button
```

---

## Acceptance Criteria

1. **AC-001** — The claim submission form shall be accessible from the Dashboard "File a New Claim" quick link, the Claims list "File New Claim" button, and the Policy Detail page "File Claim" button.

2. **AC-002** — Agents must select an active, non-cancelled policy from a dropdown before proceeding. If the policyholder has no active policies, an informational message shall appear.

3. **AC-003** — The multi-step wizard shall enforce sequential navigation — users cannot skip to Step 3 without completing Step 1 and Step 2. Navigation back is allowed at any step.

4. **AC-004** — The following fields are required at Step 1: Policy Number, Claim Type, Claimant Name, Claimant Phone Number, and Claimant Email. Submitting with any required field empty shall display field-level validation errors and prevent navigation to Step 2.

5. **AC-005** — The Date of Loss field must be validated to reject any date in the future. If a future date is entered, the system shall display: *"Date of loss cannot be in the future. Please enter the actual date when the loss occurred."*

6. **AC-006** — The Date of Loss must fall within the policy's effective and expiration dates. A claim cannot be filed for a loss that occurred before the policy's effective date or after its expiration date.

7. **AC-007** — Supporting documents attached at Step 3 must be in an approved format: PDF, JPG, PNG, HEIC, or DOCX. Maximum file size per attachment is 25 MB. Maximum total upload size per claim is 100 MB.

8. **AC-008** — Upon successful submission, the system shall: (a) generate a unique claim number in the format `CLM-{YYYY}-{TYPE}-{NNNNN}`, (b) display a confirmation panel with the claim number, (c) send a confirmation email to the claimant's email address, and (d) initiate adjuster assignment workflow.

9. **AC-009** — The claim detail view shall display the full claim information including: claim number, associated policy, claimant details, incident description, adjuster assignment, current status, status history timeline, and attached documents.

10. **AC-010** — When a claim has been denied, the claim detail view shall display a "Denial Reason" section containing the denial reason code and a plain-language explanation for the denial.

---

## Claim Status Lifecycle

```
Submitted → Under Review → Pending Information → Approved → Closed
                        ↘ Denied
```

| Status             | Description                                                    |
|--------------------|----------------------------------------------------------------|
| Submitted          | Claim received, pending assignment to adjuster                 |
| Under Review       | Assigned adjuster is actively evaluating the claim             |
| Pending Information| Adjuster has requested additional information from claimant    |
| Approved           | Claim approved; settlement amount determined                   |
| Denied             | Claim denied; denial reason recorded                           |
| Closed             | Settlement paid; claim case closed                             |

---

## Business Rules

- **BR-001**: A single policy may have a maximum of 10 open claims at any given time.
- **BR-002**: The estimated damage amount must be a positive numeric value greater than $0.
- **BR-003**: If "Police Report Filed" is checked, the police report number field becomes required.
- **BR-004**: Claims for the same incident (same date, location, and description) on the same policy will be flagged as potential duplicates for adjuster review.
- **BR-005**: Denied claims can be appealed within 30 days of the denial date. After 30 days, the claim is locked.

---

## Non-Functional Requirements

- **NFR-001 Performance**: Claim submission shall complete and return the claim number within 5 seconds.
- **NFR-002 File Storage**: Uploaded documents shall be stored in encrypted cloud object storage (S3-compatible).
- **NFR-003 Notifications**: Claim status change notifications shall be sent to the claimant via email within 2 minutes of the status change.
- **NFR-004 Data Retention**: Closed claim records and associated documents must be retained for a minimum of 7 years per regulatory requirements.

---

## Test Coverage

| Test ID                    | Test Type   | Covered AC        |
|----------------------------|-------------|-------------------|
| ClaimRegressionTest        | Regression  | AC-001 through AC-010 |
| claim_submission.feature   | BDD         | AC-001 through AC-008 |
| claim_tracking.feature     | BDD         | AC-009, AC-010    |
| PolicyClaimIntegrationTest | Integration | AC-001, AC-008, AC-009 |
