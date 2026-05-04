# FR-003 Claim Submission — Test Cases

Comprehensive test-case suite for FR-003 Claim Submission covering the four-step wizard, required-field validation, date-of-loss policy-window enforcement, document upload limits, claim-number generation, denial display, and the documented business rules. Both BDD Gherkin scenarios and a traditional tabular catalog are provided.

## Scope & Traceability

| Reference | Description | Source |
|-----------|-------------|--------|
| AC-001 | Claim submission accessible from Dashboard / Claims list / Policy detail | `FR-003-ClaimSubmission.md` |
| AC-002 | Active, non-cancelled policy must be selected | `FR-003-ClaimSubmission.md` |
| AC-003 | Wizard enforces sequential navigation; back is allowed | `FR-003-ClaimSubmission.md` |
| AC-004 | Required Step-1 fields: Policy Number, Claim Type, Claimant Name, Phone, Email | `FR-003-ClaimSubmission.md` |
| AC-005 | Date of Loss cannot be in the future | `FR-003-ClaimSubmission.md` |
| AC-006 | Date of Loss must lie within policy effective↔expiration | `FR-003-ClaimSubmission.md` |
| AC-007 | Document formats PDF/JPG/PNG/HEIC/DOCX; per-file 25 MB; total 100 MB | `FR-003-ClaimSubmission.md` |
| AC-008 | Submission generates `CLM-{YYYY}-{TYPE}-{NNNNN}`; confirmation panel; email; adjuster workflow | `FR-003-ClaimSubmission.md` |
| AC-009 | Claim detail view exposes all claim attributes | `FR-003-ClaimSubmission.md` |
| AC-010 | Denied claim shows denial reason code + plain-language explanation | `FR-003-ClaimSubmission.md` |
| BR-001 | Max 10 open claims per policy | `FR-003-ClaimSubmission.md` |
| BR-002 | Estimated damage > $0 | `FR-003-ClaimSubmission.md` |
| BR-003 | Police report number required when "Police Report Filed" checked | `FR-003-ClaimSubmission.md` |
| BR-004 | Duplicate-incident detection (same date/location/description) flags for adjuster review | `FR-003-ClaimSubmission.md` |
| BR-005 | Denied claim appealable within 30 days; locked after 30 | `FR-003-ClaimSubmission.md` |
| Entity rule | Description `@Size(max = 2000)` and `@NotBlank` (`Claim.java`) | `backend/.../entity/Claim.java` |
| Service rule | Date-of-loss must be within policy `effectiveDate..expirationDate`; claim only against ACTIVE policy | `backend/.../service/ClaimService.java` |

> Note: The orchestrator scope referenced "BR-005 max 10 open claims/policy". The actual numbering in `FR-003-ClaimSubmission.md` is BR-001 for that rule. This file uses the requirement-document numbering. Every BR-NNN listed in the requirements is covered.

## Coverage Matrix

| Sub-area | Positive | Negative | Boundary | Exception | Security |
|----------|---------:|---------:|---------:|----------:|---------:|
| End-to-end wizard submission (AC-001, AC-002, AC-008) | 3 | 0 | 0 | 0 | 0 |
| Wizard sequencing & back-button (AC-003) | 1 | 2 | 0 | 0 | 0 |
| Required fields (AC-004, entity required) | 0 | 8 | 0 | 0 | 0 |
| Policy state (AC-002) | 0 | 1 | 0 | 0 | 0 |
| Date of Loss (AC-005, AC-006) | 0 | 0 | 6 | 0 | 0 |
| Description size (entity `@Size(max=2000)`) | 0 | 0 | 5 | 0 | 0 |
| Document upload (AC-007) | 0 | 0 | 8 | 2 | 1 |
| BR-001 max open claims | 0 | 0 | 2 | 0 | 0 |
| BR-002 estimated damage > $0 | 0 | 0 | 2 | 0 | 0 |
| BR-003 police report number required | 0 | 0 | 2 | 0 | 0 |
| BR-004 duplicate-incident flag | 1 | 0 | 0 | 0 | 0 |
| BR-005 30-day appeal window | 0 | 0 | 2 | 0 | 0 |
| Claim detail / denial (AC-009, AC-010) | 2 | 0 | 0 | 0 | 0 |
| Authorization / XSS / polyglot | 0 | 0 | 0 | 0 | 2 |
| **Totals** | **7** | **11** | **27** | **2** | **3** |

> Total test cases: **50**.

## BDD Scenarios

```gherkin
# =============================================================================
# Feature: Claim Submission — Test Catalog
# Requirement: FR-003 Claim Submission
# Validates: AC-001..AC-010, BR-001..BR-005, entity Claim @Size(max=2000)
# =============================================================================

@claim @claim-submission @regression
Feature: Claim Submission — Test Catalog
  As a Kemper Insurance agent or customer
  I want the multi-step claim wizard to enforce all documented acceptance
  criteria, business rules, and security boundaries
  So that claims are submitted with valid data, traceable identifiers, and
  no unauthorized data access.

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent has the "CLAIMS_FILER" role
    And the agent navigates to "File a New Claim"

  # ------------------------------------------------------------------ #
  # Positive — wizard end-to-end                                       #
  # ------------------------------------------------------------------ #

  @positive @smoke @claim @wizard @auto-claim
  Scenario: TC-FR003-001 Submit a complete Auto collision claim end-to-end
    # Validates: AC-001, AC-002, AC-003, AC-008
    Given an active Auto policy "POL-AUTO-20240115-001" exists
    When the agent selects policy "POL-AUTO-20240115-001"
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details
      | Name  | Michael Chen           |
      | Phone | 773-555-0202           |
      | Email | michael.chen@gmail.com |
    And the agent proceeds to Step 2
    And the agent enters incident details
      | Date of Loss     | within policy window                    |
      | Time of Loss     | 14:35                                   |
      | Location         | Michigan Ave & E Wacker Dr, Chicago, IL |
      | Description      | Vehicle rear-ended at a stoplight.      |
      | Estimated Damage | 4500                                    |
    And the agent proceeds to Step 3
    And the agent uploads a 1 MB PDF
    And the agent proceeds to Step 4
    And the agent checks "Certify accuracy"
    And the agent checks "Terms acknowledgment"
    And the agent submits the claim
    Then the claim should be persisted
    And the response should include a confirmation panel
    And a confirmation email should be sent to "michael.chen@gmail.com"
    And the adjuster-assignment workflow should be initiated

  @positive @critical @claim @wizard @claim-number
  Scenario: TC-FR003-002 Generated claim number matches CLM-{YYYY}-{TYPE}-{NNNNN}
    # Validates: AC-008
    Given an active Auto policy "POL-AUTO-20240115-001" exists
    When the agent submits a complete Auto comprehensive claim
    Then the response claim number should match the regex `^CLM-\d{4}-(AUTO|HOME|LIFE|COMMERCIAL)-\d{5}$`
    And the year segment should equal the current year
    And the type segment should equal the claim type uppercased

  @positive @regression @claim @home-claim
  Scenario: TC-FR003-003 Submit a Home water-damage claim end-to-end
    # Validates: AC-001, AC-008
    Given an active Home policy "POL-HOME-20231001-042" exists
    When the agent submits a complete Home Water-Damage claim with valid data
    Then the claim should be persisted with a unique claim number

  @positive @regression @claim @wizard
  Scenario: TC-FR003-004 Back button preserves entered data across wizard steps
    # Validates: AC-003
    Given the agent has filled all Step 1 required fields
    And the agent has navigated to Step 2 and entered all required Step 2 fields
    When the agent clicks Back to return to Step 1
    And the agent clicks Next to return to Step 2
    Then all previously entered values on Step 1 and Step 2 should still be present

  @positive @regression @claim @business-rule
  Scenario: TC-FR003-005 Duplicate-incident submission flagged for adjuster review
    # Validates: BR-004
    Given a claim already exists for policy "POL-AUTO-20240115-001" with date of loss "2024-01-28", location "Chicago, IL", description "Rear-end at stoplight"
    When the agent submits a new claim on the same policy with identical date / location / description
    Then the claim should be persisted
    And the claim should be flagged as "POSSIBLE_DUPLICATE" for adjuster review

  @positive @regression @claim @claim-detail
  Scenario: TC-FR003-006 Claim detail view exposes all claim attributes
    # Validates: AC-009
    Given a claim "CLM-2024-AUTO-00441" exists
    When the agent opens claim "CLM-2024-AUTO-00441"
    Then the detail view should display claim number, associated policy, claimant details, incident description, adjuster assignment, current status, status-history timeline, and attached documents

  @positive @regression @claim @denied-claim
  Scenario: TC-FR003-007 Denied claim displays denial reason code + plain-language explanation
    # Validates: AC-010
    Given a denied claim "CLM-2023-AUTO-00892" with denial code "POL-EXCL-12" and explanation "Loss occurred outside coverage period"
    When the agent opens claim "CLM-2023-AUTO-00892"
    Then a "Denial Reason" section should be visible
    And it should display the denial code "POL-EXCL-12"
    And it should display the plain-language explanation

  # ------------------------------------------------------------------ #
  # Wizard sequencing — negative                                       #
  # ------------------------------------------------------------------ #

  @negative @regression @claim @wizard
  Scenario: TC-FR003-008 Wizard prevents skipping from Step 1 to Step 3
    # Validates: AC-003
    Given the agent is on Step 1 of the wizard
    When the agent attempts to navigate directly to Step 3 (e.g., manipulating URL or clicking the Step 3 indicator)
    Then the wizard should remain at the highest completed step
    And no Step 2 data should be bypassed

  @negative @regression @claim @wizard
  Scenario: TC-FR003-009 Wizard cannot submit from Step 2
    # Validates: AC-003
    Given the agent has completed Step 1 and Step 2
    When the agent attempts to invoke claim submission from Step 2 (e.g., direct API POST or hidden submit)
    Then the request should be rejected
    And the claim should not be persisted

  # ------------------------------------------------------------------ #
  # Required-field validation — negative                               #
  # ------------------------------------------------------------------ #

  @negative @regression @claim
  Scenario Outline: TC-FR003-010..014 Step-1 required field validation
    # Validates: AC-004
    When the agent attempts to advance from Step 1 with "<missing_field>" left empty
    Then a field-level validation error should be shown for "<missing_field>"
    And navigation to Step 2 should be blocked

    Examples:
      | missing_field   |
      | Policy Number   |
      | Claim Type      |
      | Claimant Name   |
      | Claimant Phone  |
      | Claimant Email  |

  @negative @regression @claim
  Scenario: TC-FR003-015 Step-2 missing Date of Loss is rejected
    # Validates: AC-005, AC-006
    Given the agent has completed Step 1
    When the agent attempts to advance from Step 2 without entering Date of Loss
    Then a field-level validation error should be shown for Date of Loss

  @negative @regression @claim
  Scenario: TC-FR003-016 Step-2 missing Description is rejected (entity @NotBlank)
    Given the agent has completed Step 1
    When the agent attempts to advance from Step 2 with an empty Description
    Then a field-level validation error should be shown for Description

  @negative @regression @claim @wizard
  Scenario: TC-FR003-017 Step-4 submit blocked when "Certify accuracy" unchecked
    Given the agent has completed Steps 1-3
    When the agent attempts to submit at Step 4 without checking "Certify accuracy"
    Then a validation error should be shown
    And the claim should not be submitted

  # ------------------------------------------------------------------ #
  # Policy state — negative                                            #
  # ------------------------------------------------------------------ #

  @negative @regression @claim @business-rule
  Scenario: TC-FR003-018 Cannot file claim against a cancelled / inactive policy
    # Validates: AC-002 + ClaimService.createClaim ACTIVE check
    Given a cancelled policy "POL-AUTO-CANCELLED-001" exists
    When the agent attempts to file a claim against "POL-AUTO-CANCELLED-001"
    Then the create attempt should be rejected with a message about the policy not being ACTIVE

  # ------------------------------------------------------------------ #
  # Boundary — Date of Loss                                            #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @claim
  Scenario Outline: TC-FR003-019..024 Date of Loss boundary enforcement
    # Validates: AC-005, AC-006
    Given an active policy with effective date 2024-01-01 and expiration date 2024-12-31
    When the agent submits a claim with date of loss "<date>"
    Then the submission should "<outcome>"

    Examples:
      | date              | outcome                                                      |
      | tomorrow          | be rejected ("Date of loss cannot be in the future...")      |
      | today             | be accepted (today is allowed when within policy window)     |
      | 2024-01-01        | be accepted (equal to effective date)                        |
      | 2023-12-31        | be rejected (one day before effective date)                  |
      | 2024-12-31        | be accepted (equal to expiration date)                       |
      | 2025-01-01        | be rejected (one day after expiration date)                  |

  # ------------------------------------------------------------------ #
  # Boundary — Description size (entity @Size(max=2000))               #
  # ------------------------------------------------------------------ #

  @boundary @claim
  Scenario Outline: TC-FR003-025..029 Description size boundary enforcement
    # Validates: Claim.java @NotBlank @Size(max=2000)
    When the agent submits a claim with a description of "<length>" characters
    Then the submission should "<outcome>"

    Examples:
      | length | outcome                                                       |
      | 0      | be rejected (description is required, @NotBlank)              |
      | 1      | be accepted                                                   |
      | 1999   | be accepted                                                   |
      | 2000   | be accepted (exact @Size max)                                 |
      | 2001   | be rejected with size validation error                        |

  # ------------------------------------------------------------------ #
  # Boundary — Document upload (AC-007)                                #
  # ------------------------------------------------------------------ #

  @boundary @upload @claim
  Scenario Outline: TC-FR003-030..035 Document upload size & format boundaries
    # Validates: AC-007
    Given the agent is on Step 3 of the wizard
    When the agent uploads "<file>"
    Then the upload should "<outcome>"

    Examples:
      | file                                                     | outcome                                          |
      | a 25 MB PDF                                              | be accepted (at per-file maximum)                |
      | a 25 MB + 1 byte PDF                                     | be rejected with "exceeds 25 MB" error           |
      | five 20 MB PDFs (cumulative 100 MB)                      | be accepted (at total maximum)                   |
      | five 20 MB PDFs + 1 byte additional file (100 MB+1 byte) | be rejected with "exceeds 100 MB total" error    |
      | a 1 MB PNG                                               | be accepted (allowed format)                     |
      | a 1 MB JPG                                               | be accepted (allowed format)                     |

  @boundary @upload @claim @security
  Scenario: TC-FR003-036 Disallowed format `.exe` is rejected
    # Validates: AC-007
    Given the agent is on Step 3 of the wizard
    When the agent uploads a 1 MB file named "malware.exe"
    Then the upload should be rejected with an unsupported-format error

  @boundary @upload @claim
  Scenario: TC-FR003-037 Disallowed format `.zip` is rejected
    # Validates: AC-007 (PDF/JPG/PNG/HEIC/DOCX only)
    Given the agent is on Step 3 of the wizard
    When the agent uploads a 1 MB file named "evidence.zip"
    Then the upload should be rejected with an unsupported-format error

  # ------------------------------------------------------------------ #
  # Boundary — BR-001 max 10 open claims per policy                    #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @claim
  Scenario: TC-FR003-038 10th open claim on a policy is allowed
    # Validates: BR-001
    Given policy "POL-AUTO-MULTI-001" already has 9 open claims
    When the agent submits a 10th claim on policy "POL-AUTO-MULTI-001"
    Then the submission should be accepted

  @boundary @business-rule @claim
  Scenario: TC-FR003-039 11th open claim on a policy is rejected
    # Validates: BR-001
    Given policy "POL-AUTO-MULTI-001" already has 10 open claims
    When the agent submits an 11th claim on policy "POL-AUTO-MULTI-001"
    Then the submission should be rejected with a "max 10 open claims per policy" error

  # ------------------------------------------------------------------ #
  # Boundary — BR-002 estimated damage > $0                            #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @claim
  Scenario: TC-FR003-040 Estimated damage exactly $0 is rejected
    # Validates: BR-002
    When the agent submits a claim with estimated damage 0
    Then the submission should be rejected with an estimated-damage validation error

  @boundary @business-rule @claim
  Scenario: TC-FR003-041 Estimated damage $0.01 is accepted
    # Validates: BR-002
    When the agent submits a claim with estimated damage 0.01
    Then the submission should be accepted

  # ------------------------------------------------------------------ #
  # Boundary — BR-003 police report number required when checked       #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @claim
  Scenario: TC-FR003-042 Police report number required when "Police Report Filed" checked
    # Validates: BR-003
    Given "Police Report Filed" is checked at Step 2
    When the agent advances without supplying the police report number
    Then a validation error should be shown for police report number

  @boundary @business-rule @claim
  Scenario: TC-FR003-043 Police report number not required when "Police Report Filed" unchecked
    # Validates: BR-003
    Given "Police Report Filed" is unchecked at Step 2
    When the agent advances without supplying the police report number
    Then the wizard should advance to Step 3 without error

  # ------------------------------------------------------------------ #
  # Boundary — BR-005 30-day appeal window                             #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @claim
  Scenario: TC-FR003-044 Denied claim within 30 days of denial is appealable
    # Validates: BR-005
    Given a claim was denied 30 days ago
    When the claimant submits an appeal
    Then the appeal should be accepted

  @boundary @business-rule @claim
  Scenario: TC-FR003-045 Denied claim 31 days after denial is locked
    # Validates: BR-005
    Given a claim was denied 31 days ago
    When the claimant submits an appeal
    Then the appeal should be rejected with a "claim locked after 30-day appeal window" error

  # ------------------------------------------------------------------ #
  # Exception — service availability                                   #
  # ------------------------------------------------------------------ #

  @exception @upload @claim
  Scenario: TC-FR003-046 Virus-scan service down during upload
    Given the virus-scan service is unavailable
    When the agent uploads a valid 1 MB PDF
    Then the upload should be rejected or queued with a clear "scan unavailable, please retry" message
    And no unscanned file should be persisted to permanent storage

  @exception @upload @claim
  Scenario: TC-FR003-047 Storage service unavailable during upload
    Given the document storage backend is unavailable
    When the agent uploads a valid 1 MB PDF
    Then the upload should fail with a generic "Unable to attach document. Please try again." message
    And no partial file metadata should be persisted

  # ------------------------------------------------------------------ #
  # Security                                                           #
  # ------------------------------------------------------------------ #

  @security @claim @authorization
  Scenario: TC-FR003-048 Claim IDOR — user A cannot view user B's claim
    Given user A owns claim "CLM-2024-AUTO-00441"
    And user B is logged in
    When user B requests "GET /api/claims/CLM-2024-AUTO-00441"
    Then the response should be 403 Forbidden
    And the response body should not leak claim details

  @security @claim @upload
  Scenario: TC-FR003-049 Polyglot / HTML file is blocked at upload
    # Validates: AC-007 + content-type sniffing
    When the agent uploads "polyglot.pdf" whose actual content begins with "<html><script>"
    Then the upload should be rejected via MIME-type / magic-byte verification
    And no file should be persisted to storage

  @security @claim @xss
  Scenario: TC-FR003-050 Description sanitized for XSS on render
    When the agent submits a claim with description `<script>alert('xss')</script>`
    Then the persisted description value should be HTML-escaped on render
    And no script should execute when the claim detail page is opened
```

## Traditional Test Cases

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|--------------|---------|------|-------|---------------|-------|-----------------|----------|
| TC-FR003-001 | AC-001, AC-002, AC-003, AC-008 | Positive | End-to-end Auto collision claim submission | Active Auto policy "POL-AUTO-20240115-001"; agent has CLAIMS_FILER | 1. Open claim wizard.<br/>2. Step 1: select policy + type + claimant.<br/>3. Step 2: enter incident details with valid date.<br/>4. Step 3: upload 1 MB PDF.<br/>5. Step 4: check both certifications and submit. | Claim persisted; confirmation panel with claim number; email sent; adjuster workflow triggered. | P1 |
| TC-FR003-002 | AC-008 | Positive | Claim number conforms to CLM-{YYYY}-{TYPE}-{NNNNN} | Active Auto policy exists | 1. Submit complete claim.<br/>2. Read response claim number. | Claim number matches regex `^CLM-\d{4}-(AUTO\|HOME\|LIFE\|COMMERCIAL)-\d{5}$`; year = current year; type = upper-cased claim type. | P1 |
| TC-FR003-003 | AC-001, AC-008 | Positive | End-to-end Home water-damage claim submission | Active Home policy "POL-HOME-20231001-042" | 1. Submit complete Home Water-Damage claim with valid data. | Claim persisted; unique claim number generated. | P1 |
| TC-FR003-004 | AC-003 | Positive | Back button preserves data across wizard steps | Step 1 + Step 2 fully completed | 1. Click Back to return to Step 1.<br/>2. Click Next to return to Step 2. | All Step 1 and Step 2 values still populated. | P2 |
| TC-FR003-005 | BR-004 | Positive | Duplicate-incident submission flagged for adjuster review | Existing claim on policy with same date/location/description | 1. Submit new claim on same policy with identical date/location/description. | Claim persisted; flagged "POSSIBLE_DUPLICATE" for adjuster review. | P2 |
| TC-FR003-006 | AC-009 | Positive | Claim detail view exposes all required attributes | Claim "CLM-2024-AUTO-00441" exists | 1. Open claim "CLM-2024-AUTO-00441". | Detail view shows claim number, policy, claimant, description, adjuster, status, status-history timeline, attached documents. | P1 |
| TC-FR003-007 | AC-010 | Positive | Denied claim shows denial code + explanation | Denied claim "CLM-2023-AUTO-00892" with code + explanation | 1. Open denied claim. | "Denial Reason" section visible with code and plain-language explanation. | P1 |
| TC-FR003-008 | AC-003 | Negative | Cannot skip from Step 1 to Step 3 | Agent on Step 1 | 1. Attempt URL/UI manipulation to land on Step 3. | Wizard stays at the highest completed step; no data bypassed. | P1 |
| TC-FR003-009 | AC-003 | Negative | Cannot submit from Step 2 | Step 1 + Step 2 completed | 1. Attempt direct API POST or hidden submit from Step 2. | Request rejected; claim not persisted. | P1 |
| TC-FR003-010 | AC-004 | Negative | Step-1 missing Policy Number | Agent on Step 1 | 1. Click Next without Policy Number. | Field-level validation error on Policy Number; cannot advance. | P1 |
| TC-FR003-011 | AC-004 | Negative | Step-1 missing Claim Type | Agent on Step 1 | 1. Click Next without Claim Type. | Field-level validation error on Claim Type. | P1 |
| TC-FR003-012 | AC-004 | Negative | Step-1 missing Claimant Name | Agent on Step 1 | 1. Click Next without Claimant Name. | Field-level validation error on Claimant Name. | P1 |
| TC-FR003-013 | AC-004 | Negative | Step-1 missing Claimant Phone | Agent on Step 1 | 1. Click Next without Claimant Phone. | Field-level validation error on Claimant Phone. | P1 |
| TC-FR003-014 | AC-004 | Negative | Step-1 missing Claimant Email | Agent on Step 1 | 1. Click Next without Claimant Email. | Field-level validation error on Claimant Email. | P1 |
| TC-FR003-015 | AC-005, AC-006 | Negative | Step-2 missing Date of Loss | Step 1 complete | 1. Click Next on Step 2 without Date of Loss. | Validation error on Date of Loss. | P1 |
| TC-FR003-016 | Entity `@NotBlank` | Negative | Step-2 missing Description | Step 1 complete | 1. Click Next on Step 2 with empty Description. | Validation error on Description. | P1 |
| TC-FR003-017 | AC-008 | Negative | Step-4 submit blocked without Certify accuracy | Steps 1-3 complete | 1. At Step 4, leave "Certify accuracy" unchecked.<br/>2. Click Submit. | Validation error; claim not submitted. | P1 |
| TC-FR003-018 | AC-002 | Negative | Cannot file claim against cancelled policy | Policy "POL-AUTO-CANCELLED-001" exists with status "Cancelled" | 1. Attempt to file claim against cancelled policy.<br/>2. Submit. | Reject with "Claims can only be filed against ACTIVE policies" message. | P1 |
| TC-FR003-019 | AC-005 | Boundary | Date of Loss = tomorrow (future) | Active policy | 1. Set Date of Loss = tomorrow.<br/>2. Advance from Step 2. | Reject: "Date of loss cannot be in the future..." | P1 |
| TC-FR003-020 | AC-005 | Boundary | Date of Loss = today (allowed when within policy window) | Active policy whose window includes today | 1. Set Date of Loss = today.<br/>2. Advance. | Accept. | P1 |
| TC-FR003-021 | AC-006 | Boundary | Date of Loss = policy effective date | Active policy effective 2024-01-01 | 1. Set Date of Loss = 2024-01-01.<br/>2. Advance. | Accept (equal to effective date). | P1 |
| TC-FR003-022 | AC-006 | Boundary | Date of Loss = effective date − 1 | Active policy effective 2024-01-01 | 1. Set Date of Loss = 2023-12-31. | Reject (one day before effective). | P1 |
| TC-FR003-023 | AC-006 | Boundary | Date of Loss = expiration date | Active policy expiring 2024-12-31 | 1. Set Date of Loss = 2024-12-31. | Accept (equal to expiration). | P1 |
| TC-FR003-024 | AC-006 | Boundary | Date of Loss = expiration date + 1 | Active policy expiring 2024-12-31 | 1. Set Date of Loss = 2025-01-01. | Reject (one day after expiration). | P1 |
| TC-FR003-025 | Entity `@NotBlank` | Boundary | Description 0 chars | Step 2 reachable | 1. Submit description "". | Reject (description required). | P2 |
| TC-FR003-026 | Entity `@Size(max=2000)` | Boundary | Description 1 char | Step 2 reachable | 1. Submit description of length 1. | Accept. | P3 |
| TC-FR003-027 | Entity `@Size(max=2000)` | Boundary | Description 1999 chars | Step 2 reachable | 1. Submit description of length 1999. | Accept. | P2 |
| TC-FR003-028 | Entity `@Size(max=2000)` | Boundary | Description 2000 chars (exact max) | Step 2 reachable | 1. Submit description of length 2000. | Accept (exact `@Size(max=2000)`). | P1 |
| TC-FR003-029 | Entity `@Size(max=2000)` | Boundary | Description 2001 chars | Step 2 reachable | 1. Submit description of length 2001. | Reject with size validation error. | P1 |
| TC-FR003-030 | AC-007 | Boundary | Single file at exactly 25 MB | Step 3 reachable | 1. Upload a 25 MB PDF. | Accept (at per-file max). | P1 |
| TC-FR003-031 | AC-007 | Boundary | Single file at 25 MB + 1 byte | Step 3 reachable | 1. Upload a 25 MB + 1 byte PDF. | Reject "exceeds 25 MB". | P1 |
| TC-FR003-032 | AC-007 | Boundary | Cumulative 100 MB across files | Step 3 reachable | 1. Upload five 20 MB PDFs (sum = 100 MB). | Accept (at total max). | P1 |
| TC-FR003-033 | AC-007 | Boundary | Cumulative 100 MB + 1 byte across files | Step 3 reachable | 1. Upload files totalling 100 MB + 1 byte. | Reject "exceeds 100 MB total". | P1 |
| TC-FR003-034 | AC-007 | Boundary | Allowed format PDF accepted | Step 3 reachable | 1. Upload a valid 1 MB PDF. | Accept. | P2 |
| TC-FR003-035 | AC-007 | Boundary | Allowed format JPG / PNG accepted | Step 3 reachable | 1. Upload a valid 1 MB JPG.<br/>2. Upload a valid 1 MB PNG. | Both accepted. | P2 |
| TC-FR003-036 | AC-007 | Boundary | Disallowed format `.exe` rejected | Step 3 reachable | 1. Upload a 1 MB file named "malware.exe". | Reject with unsupported-format error. | P1 |
| TC-FR003-037 | AC-007 | Boundary | Disallowed format `.zip` rejected | Step 3 reachable | 1. Upload a 1 MB file named "evidence.zip". | Reject with unsupported-format error. | P2 |
| TC-FR003-038 | BR-001 | Boundary | 10th open claim allowed on policy | Policy with 9 open claims | 1. Submit a 10th claim. | Accept. | P1 |
| TC-FR003-039 | BR-001 | Boundary | 11th open claim rejected on policy | Policy with 10 open claims | 1. Submit an 11th claim. | Reject "max 10 open claims per policy". | P1 |
| TC-FR003-040 | BR-002 | Boundary | Estimated damage = $0 rejected | Step 2 reachable | 1. Submit claim with estimated damage = 0. | Reject with estimated-damage validation error. | P1 |
| TC-FR003-041 | BR-002 | Boundary | Estimated damage = $0.01 accepted | Step 2 reachable | 1. Submit claim with estimated damage = 0.01. | Accept. | P2 |
| TC-FR003-042 | BR-003 | Boundary | Police report number required when "Police Report Filed" checked | Step 2 reachable | 1. Check "Police Report Filed".<br/>2. Advance without report number. | Validation error on police report number. | P1 |
| TC-FR003-043 | BR-003 | Boundary | Police report number not required when unchecked | Step 2 reachable | 1. Leave "Police Report Filed" unchecked.<br/>2. Advance without report number. | Wizard advances. | P2 |
| TC-FR003-044 | BR-005 | Boundary | Denial appeal at day-30 accepted | Claim denied 30 days ago | 1. Submit appeal. | Accept. | P1 |
| TC-FR003-045 | BR-005 | Boundary | Denial appeal at day-31 rejected | Claim denied 31 days ago | 1. Submit appeal. | Reject "claim locked after 30-day appeal window". | P1 |
| TC-FR003-046 | AC-007 | Exception | Virus-scan service down during upload | Virus-scan service unavailable | 1. Upload a valid 1 MB PDF. | Upload rejected or queued with "scan unavailable, please retry" message; no unscanned file persisted. | P1 |
| TC-FR003-047 | AC-007 | Exception | Storage service unavailable during upload | Storage backend unavailable | 1. Upload a valid 1 MB PDF. | Generic "Unable to attach document. Please try again." message; no partial metadata persisted. | P1 |
| TC-FR003-048 | AC-009 | Security | Claim IDOR — user A cannot read user B's claim | User A owns claim "CLM-2024-AUTO-00441"; user B logged in | 1. As user B issue `GET /api/claims/CLM-2024-AUTO-00441`. | 403 Forbidden; no claim details in body. | P1 |
| TC-FR003-049 | AC-007 | Security | Polyglot / HTML file blocked at upload | Step 3 reachable | 1. Upload "polyglot.pdf" whose magic bytes are `<html><script>`. | Reject via MIME-type / magic-byte verification; no file persisted. | P1 |
| TC-FR003-050 | AC-009 | Security | Description sanitized for XSS on render | Submit allowed | 1. Submit claim with description `<script>alert('xss')</script>`.<br/>2. Open claim detail page. | Persisted value HTML-escaped on render; no script execution. | P1 |

## QA Review Checklist

### Step 1: Coverage Review
- [ ] All acceptance criteria (AC-001..AC-010) have at least one positive test case
- [ ] All Step-1 required fields (Policy Number, Claim Type, Claimant Name, Phone, Email) plus Step-2 Date of Loss and Description and Step-4 certifications have a "missing required field" negative test case
- [ ] All claim status values (Submitted, Under Review, Pending Information, Approved, Denied, Closed) are exercised via wizard, denied-claim view, and appeal-window tests
- [ ] Security scenarios cover authentication, authorization (IDOR), and input sanitization (XSS, polyglot/MIME-type)
- [ ] Every business rule (BR-001..BR-005) has at least one explicit boundary or rule-enforcement test case
- [ ] Both sides of every boundary threshold (date of loss ±, description size, file size 25 MB / total 100 MB, max 10 open claims, $0 estimated damage, 30-day appeal) are covered

### Step 2: Quality Review
- [ ] Each test case has a clear, single expected result
- [ ] Preconditions are specific and achievable (concrete policy numbers, claim numbers, role names, file sizes)
- [ ] Steps are action-oriented (UI clicks or API verb + endpoint, not implementation-specific Java method calls)
- [ ] Test data is realistic and varied (different claim types, file formats, policy windows)

### Step 3: BDD Review
- [ ] Each scenario is independently runnable (Background covers shared login + navigation to wizard)
- [ ] Background steps apply to all scenarios in the file
- [ ] Step definitions can be reused across feature files (`claim_submission.feature`, `claim_tracking.feature`)
- [ ] Data tables / Scenario Outlines are used for multi-value inputs (Step-1 missing-field outline, Date-of-Loss outline, description-size outline, document-upload outline)

### Step 4: Refinement Prompts
Use prompts of the form:

"Review the generated test cases in `docs/test-cases/FR-003-ClaimSubmission-test-cases.md`. Identify gaps for AC-008 (email-content templating). Add 3 boundary tests for the estimated-damage field upper bound. Rewrite TC-FR003-046 to specify the exact retry-queue behavior. Convert TC-FR003-010..014 to a single Scenario Outline with the missing-field column. Verify all test case IDs follow the TC-FR003-NNN pattern."
