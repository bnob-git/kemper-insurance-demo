# FR-002 Policy Management — Test Cases

Comprehensive test-case suite for FR-002 Policy Management covering policy listing, filtering, search, creation (Auto / Home), editing, and cancellation, plus the documented business rules. Both BDD Gherkin scenarios and a traditional tabular test catalog are provided.

## Scope & Traceability

| Reference | Description | Source |
|-----------|-------------|--------|
| AC-001 | List policies accessible to logged-in user | `FR-002-PolicyManagement.md` |
| AC-002 | Filter by coverage type (Auto / Home / Life / Commercial) | `FR-002-PolicyManagement.md` |
| AC-003 | Filter by policy status (multi-select) | `FR-002-PolicyManagement.md` |
| AC-004 | Search by policy number | `FR-002-PolicyManagement.md` |
| AC-005 | Create Auto policy with required fields | `FR-002-PolicyManagement.md` |
| AC-006 | Create Home policy with required fields | `FR-002-PolicyManagement.md` |
| AC-007 | Edit allowed fields; immutable after create | `FR-002-PolicyManagement.md` |
| AC-008 | Cancel policy with cancellation reason | `FR-002-PolicyManagement.md` |
| AC-009 | Claims tab on policy detail | `FR-002-PolicyManagement.md` |
| AC-010 | "No policies found" empty-result message | `FR-002-PolicyManagement.md` |
| BR-001 | Effective date within −30 / +90 days of today | `FR-002-PolicyManagement.md` |
| BR-002 | Expiration date after effective; 6 or 12 month standard terms | `FR-002-PolicyManagement.md` |
| BR-003 | Cancellation reason from approved list | `FR-002-PolicyManagement.md` |
| BR-004 | Duplicate VIN rejected for active policies | `FR-002-PolicyManagement.md` |
| BR-005 | Coverage limits within underwriting guidelines (Auto $500K, Home $2M) | `FR-002-PolicyManagement.md` |
| BR-006 | Premium calculated by rating engine; read-only in portal | `FR-002-PolicyManagement.md` |

> Note: The orchestrator scope referenced "BR-002 effective date / BR-003 duplicate VIN / BR-005 & BR-006 coverage limits". The actual numbering in `FR-002-PolicyManagement.md` is BR-001 (effective date), BR-004 (duplicate VIN), BR-005 (coverage limits). This file uses the requirement-document numbering. Every BR-NNN listed in the requirements is covered.

## Coverage Matrix

| Sub-area | Positive | Negative | Boundary | Exception | Security |
|----------|---------:|---------:|---------:|----------:|---------:|
| List / Filter / Search / Empty result (AC-001..AC-004, AC-010) | 5 | 0 | 0 | 0 | 0 |
| Create Auto (AC-005, BR-001, BR-002, BR-004, BR-005) | 1 | 9 | 15 | 1 | 0 |
| Create Home (AC-006, BR-005) | 1 | 4 | 2 | 0 | 0 |
| Edit (AC-007, BR-006) | 1 | 3 | 1 | 1 | 0 |
| Cancel (AC-008, BR-003) | 1 | 1 | 1 | 0 | 0 |
| Claims tab (AC-009) | 1 | 0 | 0 | 0 | 0 |
| Authorization / XSS | 1 | 0 | 0 | 0 | 3 |
| **Totals** | **11** | **17** | **19** | **2** | **3** |

> Total test cases: **52**.

## BDD Scenarios

```gherkin
# =============================================================================
# Feature: Policy Management — Test Catalog
# Requirement: FR-002 Policy Management
# Validates: AC-001..AC-010, BR-001..BR-006
# =============================================================================

@policy @regression
Feature: Policy Management — Test Catalog
  As a Kemper Insurance agent or customer
  I want the policy management module to enforce all documented acceptance
  criteria and business rules
  So that policy data integrity, authorization, and underwriting rules are
  preserved end-to-end.

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent has the "POLICY_MANAGER" role
    And the agent navigates to the Policies section

  # ------------------------------------------------------------------ #
  # Positive — list / filter / search / no-results                     #
  # ------------------------------------------------------------------ #

  @positive @smoke @policy
  Scenario: TC-FR002-001 Agent views the complete policy list
    # Validates: AC-001
    When the agent views the full list of policies
    Then the policy list should display every policy the agent manages
    And the result count label should match the number of rendered rows

  @positive @regression @policy @filter
  Scenario: TC-FR002-002 Agent filters policies by Auto coverage type
    # Validates: AC-002
    When the agent filters policies by coverage type "Auto"
    Then every visible policy should have coverage type "Auto"
    And the page should not perform a full reload

  @positive @regression @policy @filter
  Scenario: TC-FR002-003 Agent filters policies by Home coverage type
    # Validates: AC-002
    When the agent filters policies by coverage type "Home"
    Then every visible policy should have coverage type "Home"

  @positive @regression @policy @filter
  Scenario: TC-FR002-004 Agent applies multiple status filters simultaneously
    # Validates: AC-003
    When the agent filters policies by statuses "Active" and "Pending"
    Then every visible policy should have status "Active" or "Pending"

  @positive @regression @policy @search
  Scenario: TC-FR002-005 Agent searches by policy number and locates a record
    # Validates: AC-004
    When the agent enters policy number "POL-AUTO-20240115-001" in the search bar
    And the agent presses Enter
    Then the search results should contain "POL-AUTO-20240115-001"

  @positive @critical @policy @create @auto
  Scenario: TC-FR002-006 Agent creates a new Auto policy with valid VIN
    # Validates: AC-005
    Given no active Auto policy exists for VIN "WBAEW53464B330547"
    When the agent submits a new Auto policy with the following details
      | Policyholder Name | James Anderson      |
      | Date of Birth     | 04/12/1985          |
      | Effective Date    | today + 30 days     |
      | Coverage Limit    | 150000              |
      | Deductible        | 750                 |
      | VIN               | WBAEW53464B330547   |
      | Make              | BMW                 |
      | Model             | 3 Series            |
      | Year              | 2020                |
    Then the policy should be persisted with status "Pending"
    And a unique policy number should be assigned by the system
    And a save-confirmation message should be displayed

  @positive @critical @policy @create @home
  Scenario: TC-FR002-007 Agent creates a new Home policy with valid address
    # Validates: AC-006
    When the agent submits a new Home policy with the following details
      | Policyholder Name | Patricia Nguyen                       |
      | Property Address  | 1822 W Belmont Ave, Chicago IL 60657 |
      | Property Type     | Single Family                         |
      | Year Built        | 1998                                  |
      | Square Footage    | 1850                                  |
      | Effective Date    | today + 30 days                       |
      | Coverage Limit    | 350000                                |
      | Deductible        | 2500                                  |
    Then the policy should be persisted with status "Pending"
    And a unique policy number should be assigned by the system

  @positive @regression @policy @edit
  Scenario: TC-FR002-008 Agent edits an editable field on an existing policy
    # Validates: AC-007
    Given a policy with number "POL-AUTO-20240115-001" exists in the system
    When the agent opens policy "POL-AUTO-20240115-001"
    And the agent updates the coverage limit to "200000"
    And the agent saves the policy
    Then the coverage limit on the policy should now be "200000"
    And an audit-log entry should record the change

  @positive @critical @policy @cancel
  Scenario: TC-FR002-009 Agent cancels an active policy via approved reason
    # Validates: AC-008
    Given an active policy with number "POL-AUTO-20240115-001" exists
    When the agent cancels policy "POL-AUTO-20240115-001" with reason "Customer Request"
    Then the policy status should change to "Cancelled"
    And the cancellation date should equal today

  @positive @regression @policy @claims-tab
  Scenario: TC-FR002-010 Claims tab shows linked claims for a policy
    # Validates: AC-009
    Given an active policy "POL-AUTO-20240115-001" with at least one linked claim
    When the agent opens policy "POL-AUTO-20240115-001"
    And the agent navigates to the Claims tab
    Then the tab should list each linked claim with claim number, type, date submitted, and status

  @positive @regression @policy
  Scenario: TC-FR002-011 Empty filter result displays the no-results message
    # Validates: AC-010
    When the agent filters policies by status "Expired" and coverage type "Life"
    And no policies match the criteria
    Then the message "No policies found matching your search criteria." should be displayed

  # ------------------------------------------------------------------ #
  # Negative — immutable fields & missing required fields              #
  # ------------------------------------------------------------------ #

  @negative @regression @policy @edit
  Scenario Outline: TC-FR002-012..014 Immutable fields cannot be edited after create
    # Validates: AC-007
    Given a policy with number "POL-AUTO-20240115-001" exists in the system
    When the agent opens policy "POL-AUTO-20240115-001" in edit mode
    Then the field "<field>" should be read-only or absent from the edit form
    And attempting to PATCH "<field>" via the API should return 400 with a "field is immutable" error

    Examples:
      | field          |
      | policyNumber   |
      | effectiveDate  |
      | coverageType   |

  @negative @regression @policy @create @auto
  Scenario Outline: TC-FR002-015..023 Auto policy create rejects missing required field
    # Validates: AC-005
    When the agent submits a new Auto policy omitting "<missing_field>"
    Then a field-level validation error should be shown for "<missing_field>"
    And the policy should not be persisted

    Examples:
      | missing_field      |
      | Policyholder Name  |
      | Date of Birth      |
      | VIN                |
      | Vehicle Make       |
      | Vehicle Model      |
      | Vehicle Year       |
      | Effective Date     |
      | Coverage Limit     |
      | Deductible         |

  @negative @regression @policy @create @home
  Scenario Outline: TC-FR002-024..027 Home policy create rejects missing required field
    # Validates: AC-006
    When the agent submits a new Home policy omitting "<missing_field>"
    Then a field-level validation error should be shown for "<missing_field>"
    And the policy should not be persisted

    Examples:
      | missing_field    |
      | Property Address |
      | Property Type    |
      | Year Built       |
      | Square Footage   |

  # ------------------------------------------------------------------ #
  # Boundary — BR-001 effective date range (−30 / +90 days)            #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @policy @create
  Scenario Outline: TC-FR002-028..032 Effective date boundary enforcement
    # Validates: BR-001
    When the agent submits an Auto policy with effective date "<offset>"
    Then the create attempt should "<outcome>"

    Examples:
      | offset           | outcome                                |
      | today minus 31 days | be rejected with effective-date validation error |
      | today minus 30 days | succeed                              |
      | today               | succeed                              |
      | today plus 90 days  | succeed                              |
      | today plus 91 days  | be rejected with effective-date validation error |

  # ------------------------------------------------------------------ #
  # Boundary — BR-002 expiration > effective; 6 or 12 month terms      #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @policy @create
  Scenario Outline: TC-FR002-033..036 Policy term boundary enforcement
    # Validates: BR-002
    When the agent submits an Auto policy with effective "<eff>" and expiration "<exp>"
    Then the create attempt should "<outcome>"

    Examples:
      | eff   | exp                | outcome                                  |
      | today | today minus 1 day  | be rejected (expiration must be after effective) |
      | today | today plus 6 months| succeed                                  |
      | today | today plus 12 months| succeed                                 |
      | today | today plus 18 months| be rejected (non-standard term)         |

  # ------------------------------------------------------------------ #
  # Boundary — BR-003 cancellation reason from approved list           #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @policy @cancel
  Scenario: TC-FR002-037 Cancellation accepts approved reason
    # Validates: BR-003
    Given an active policy "POL-AUTO-20240115-001"
    When the agent cancels the policy with reason "Vehicle/Property Sold"
    Then the cancellation should succeed and the status should be "Cancelled"

  @negative @business-rule @policy @cancel
  Scenario: TC-FR002-038 Cancellation rejects reason not on approved list
    # Validates: BR-003
    Given an active policy "POL-AUTO-20240115-001"
    When the agent cancels the policy with reason "Lost interest"
    Then the cancellation should be rejected with a validation error
    And the policy status should remain "Active"

  # ------------------------------------------------------------------ #
  # Boundary — BR-004 duplicate VIN check                              #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @policy @create @auto
  Scenario: TC-FR002-039 Duplicate VIN against active policy is rejected
    # Validates: BR-004
    Given an active Auto policy already exists for VIN "1HGCM82633A123456"
    When the agent attempts to create a new Auto policy with VIN "1HGCM82633A123456"
    Then the create attempt should be rejected with a "VIN already insured" error

  @boundary @business-rule @policy @create @auto
  Scenario: TC-FR002-040 Duplicate VIN against cancelled policy is allowed
    # Validates: BR-004
    Given a cancelled Auto policy exists for VIN "1HGCM82633A123456"
    And no active Auto policy exists for VIN "1HGCM82633A123456"
    When the agent submits a new Auto policy with VIN "1HGCM82633A123456"
    Then the create should succeed and a new policy number should be assigned

  # ------------------------------------------------------------------ #
  # Boundary — BR-005 coverage limit underwriting guidelines           #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @policy @create
  Scenario Outline: TC-FR002-041..046 Coverage limit boundary enforcement
    # Validates: BR-005
    When the agent submits a "<coverage>" policy with coverage limit "<limit>"
    Then the create attempt should "<outcome>"

    Examples:
      | coverage | limit    | outcome                                   |
      | Auto     | 25000    | succeed (at minimum underwriting limit)   |
      | Auto     | 24999    | be rejected (below minimum)               |
      | Auto     | 500000   | succeed (at maximum underwriting limit)   |
      | Auto     | 500001   | be rejected (above maximum)               |
      | Home     | 2000000  | succeed (at maximum underwriting limit)   |
      | Home     | 2000001  | be rejected (above maximum)               |

  # ------------------------------------------------------------------ #
  # Boundary — BR-006 premium read-only                                #
  # ------------------------------------------------------------------ #

  @boundary @business-rule @policy @edit
  Scenario: TC-FR002-047 Agent cannot override system-calculated premium
    # Validates: BR-006
    Given a policy "POL-AUTO-20240115-001" with premium "1250.00"
    When the agent attempts to PATCH the premium field via the API to "100.00"
    Then the response should be 400 or the premium field should be ignored
    And the persisted premium should remain "1250.00"

  # ------------------------------------------------------------------ #
  # Exception — backend / persistence failures                         #
  # ------------------------------------------------------------------ #

  @exception @policy @create
  Scenario: TC-FR002-048 Persistence failure during policy create surfaces a user-friendly error
    Given the policy repository is unavailable
    When the agent submits a valid Auto policy
    Then the user should see a non-technical error such as "Unable to save policy. Please try again."
    And no partial policy data should be persisted
    And the failure should be recorded in the application logs

  @exception @policy @edit
  Scenario: TC-FR002-049 Database connection lost during edit triggers safe rollback
    Given a policy "POL-AUTO-20240115-001" is being edited
    When the database connection is dropped before commit
    Then the transaction should roll back
    And the policy fields should remain at their pre-edit values
    And the user should see a generic error message

  # ------------------------------------------------------------------ #
  # Security                                                           #
  # ------------------------------------------------------------------ #

  @security @policy @authorization
  Scenario: TC-FR002-050 Customer cannot view another customer's policies (IDOR)
    Given customer "alice@example.com" owns policy "POL-AUTO-20240115-001"
    And customer "bob@example.com" is logged in
    When customer "bob@example.com" requests policy "POL-AUTO-20240115-001" by URL
    Then the response should be 403 Forbidden
    And no policy details should be exposed in the response body

  @security @policy @authorization @rbac
  Scenario: TC-FR002-051 Read-only role cannot create policies
    Given the user has the "POLICY_VIEWER" role only
    When the user attempts to POST a new Auto policy
    Then the response should be 403 Forbidden
    And no policy should be created

  @security @policy @xss
  Scenario: TC-FR002-052 XSS payload in address / notes is sanitized
    When the agent submits a Home policy with property address "<script>alert('xss')</script>"
    Then the persisted address should be HTML-escaped
    And rendering the policy detail page should not execute the script
```

## Traditional Test Cases

| Test Case ID | AC/Rule | Type | Title | Preconditions | Steps | Expected Result | Priority |
|--------------|---------|------|-------|---------------|-------|-----------------|----------|
| TC-FR002-001 | AC-001 | Positive | Agent views complete policy list | Agent has at least 1 managed policy; logged in | 1. Navigate to Policies.<br/>2. Observe the rendered list and count label. | Every policy managed by the agent is listed; result-count label matches row count. | P1 |
| TC-FR002-002 | AC-002 | Positive | Filter policies by Auto coverage type | Mixed-coverage policies exist | 1. Apply coverage filter "Auto". | Only Auto policies are shown; no full page reload. | P2 |
| TC-FR002-003 | AC-002 | Positive | Filter policies by Home coverage type | Mixed-coverage policies exist | 1. Apply coverage filter "Home". | Only Home policies are shown. | P2 |
| TC-FR002-004 | AC-003 | Positive | Multi-status filter | Active + Pending policies exist | 1. Apply status filters "Active" and "Pending" simultaneously. | Only Active or Pending policies are shown. | P2 |
| TC-FR002-005 | AC-004 | Positive | Search by policy number | Policy "POL-AUTO-20240115-001" exists | 1. Enter "POL-AUTO-20240115-001" in search bar.<br/>2. Press Enter. | Policy is returned in search results. | P1 |
| TC-FR002-006 | AC-005 | Positive | Create new Auto policy with valid VIN | No active Auto policy for VIN; agent has POLICY_MANAGER | 1. Click Create Policy.<br/>2. Choose Auto.<br/>3. Fill all required fields with valid VIN.<br/>4. Save. | Policy persisted with status "Pending"; unique policy number assigned; success message displayed. | P1 |
| TC-FR002-007 | AC-006 | Positive | Create new Home policy with valid address | Agent has POLICY_MANAGER | 1. Click Create Policy.<br/>2. Choose Home.<br/>3. Fill all required fields.<br/>4. Save. | Policy persisted with status "Pending"; unique policy number assigned. | P1 |
| TC-FR002-008 | AC-007 | Positive | Edit coverage limit on existing policy | Policy "POL-AUTO-20240115-001" exists | 1. Open policy.<br/>2. Edit coverage limit to 200000.<br/>3. Save. | New coverage limit persisted; audit log entry created. | P2 |
| TC-FR002-009 | AC-008 | Positive | Cancel active policy with approved reason | Active policy "POL-AUTO-20240115-001" exists | 1. Open policy.<br/>2. Choose Cancel.<br/>3. Select reason "Customer Request".<br/>4. Confirm. | Status becomes "Cancelled"; cancellation date = today. | P1 |
| TC-FR002-010 | AC-009 | Positive | Claims tab lists linked claims | Active policy with ≥1 linked claim | 1. Open policy.<br/>2. Click Claims tab. | Tab lists each linked claim with claim number, type, date submitted, status. | P2 |
| TC-FR002-011 | AC-010 | Positive | Empty filter shows correct message | No policy matches the chosen filters | 1. Apply filters that match nothing. | Message "No policies found matching your search criteria." is displayed. | P2 |
| TC-FR002-012 | AC-007 | Negative | Cannot edit policyNumber after creation | Policy "POL-AUTO-20240115-001" exists | 1. Open policy edit form.<br/>2. Attempt to modify policyNumber.<br/>3. PATCH /policies/{id} with new policyNumber. | Field is read-only in UI; API returns 400 "field is immutable". | P1 |
| TC-FR002-013 | AC-007 | Negative | Cannot edit effectiveDate after creation | Policy "POL-AUTO-20240115-001" exists | 1. Open policy edit form.<br/>2. PATCH /policies/{id} with new effectiveDate. | API returns 400 "field is immutable". | P1 |
| TC-FR002-014 | AC-007 | Negative | Cannot edit coverageType after creation | Policy "POL-AUTO-20240115-001" exists | 1. Open policy edit form.<br/>2. PATCH /policies/{id} with new coverageType. | API returns 400 "field is immutable". | P1 |
| TC-FR002-015 | AC-005 | Negative | Auto create rejects missing Policyholder Name | Agent on create form | 1. Fill all Auto fields except Policyholder Name.<br/>2. Save. | Validation error on Policyholder Name; no persistence. | P1 |
| TC-FR002-016 | AC-005 | Negative | Auto create rejects missing Date of Birth | Agent on create form | 1. Fill all Auto fields except Date of Birth.<br/>2. Save. | Validation error on Date of Birth; no persistence. | P2 |
| TC-FR002-017 | AC-005 | Negative | Auto create rejects missing VIN | Agent on create form | 1. Fill all Auto fields except VIN.<br/>2. Save. | Validation error on VIN; no persistence. | P1 |
| TC-FR002-018 | AC-005 | Negative | Auto create rejects missing vehicle Make | Agent on create form | 1. Fill all Auto fields except Make.<br/>2. Save. | Validation error on Make. | P2 |
| TC-FR002-019 | AC-005 | Negative | Auto create rejects missing vehicle Model | Agent on create form | 1. Fill all Auto fields except Model.<br/>2. Save. | Validation error on Model. | P2 |
| TC-FR002-020 | AC-005 | Negative | Auto create rejects missing vehicle Year | Agent on create form | 1. Fill all Auto fields except Year.<br/>2. Save. | Validation error on Year. | P2 |
| TC-FR002-021 | AC-005 | Negative | Auto create rejects missing Effective Date | Agent on create form | 1. Fill all Auto fields except Effective Date.<br/>2. Save. | Validation error on Effective Date. | P1 |
| TC-FR002-022 | AC-005 | Negative | Auto create rejects missing Coverage Limit | Agent on create form | 1. Fill all Auto fields except Coverage Limit.<br/>2. Save. | Validation error on Coverage Limit. | P1 |
| TC-FR002-023 | AC-005 | Negative | Auto create rejects missing Deductible | Agent on create form | 1. Fill all Auto fields except Deductible.<br/>2. Save. | Validation error on Deductible. | P1 |
| TC-FR002-024 | AC-006 | Negative | Home create rejects missing Property Address | Agent on create form | 1. Fill all Home fields except Property Address.<br/>2. Save. | Validation error on Property Address. | P1 |
| TC-FR002-025 | AC-006 | Negative | Home create rejects missing Property Type | Agent on create form | 1. Fill all Home fields except Property Type.<br/>2. Save. | Validation error on Property Type. | P2 |
| TC-FR002-026 | AC-006 | Negative | Home create rejects missing Year Built | Agent on create form | 1. Fill all Home fields except Year Built.<br/>2. Save. | Validation error on Year Built. | P2 |
| TC-FR002-027 | AC-006 | Negative | Home create rejects missing Square Footage | Agent on create form | 1. Fill all Home fields except Square Footage.<br/>2. Save. | Validation error on Square Footage. | P2 |
| TC-FR002-028 | BR-001 | Boundary | Effective date today−31 (lower out-of-range) | Agent on Auto create form | 1. Set effective date to today − 31 days.<br/>2. Save. | Reject with effective-date validation error. | P1 |
| TC-FR002-029 | BR-001 | Boundary | Effective date today−30 (lower in-range) | Agent on Auto create form | 1. Set effective date to today − 30 days.<br/>2. Save. | Accept; policy persisted. | P1 |
| TC-FR002-030 | BR-001 | Boundary | Effective date today (mid-range) | Agent on Auto create form | 1. Set effective date to today.<br/>2. Save. | Accept; policy persisted. | P2 |
| TC-FR002-031 | BR-001 | Boundary | Effective date today+90 (upper in-range) | Agent on Auto create form | 1. Set effective date to today + 90 days.<br/>2. Save. | Accept; policy persisted. | P1 |
| TC-FR002-032 | BR-001 | Boundary | Effective date today+91 (upper out-of-range) | Agent on Auto create form | 1. Set effective date to today + 91 days.<br/>2. Save. | Reject with effective-date validation error. | P1 |
| TC-FR002-033 | BR-002 | Boundary | Expiration before effective is rejected | Agent on Auto create form | 1. Set effective = today; expiration = today − 1 day.<br/>2. Save. | Reject ("expiration must be after effective"). | P1 |
| TC-FR002-034 | BR-002 | Boundary | Standard 6-month term accepted | Agent on Auto create form | 1. Set effective = today; expiration = today + 6 months.<br/>2. Save. | Accept. | P2 |
| TC-FR002-035 | BR-002 | Boundary | Standard 12-month term accepted | Agent on Auto create form | 1. Set effective = today; expiration = today + 12 months.<br/>2. Save. | Accept. | P2 |
| TC-FR002-036 | BR-002 | Boundary | Non-standard 18-month term rejected | Agent on Auto create form | 1. Set effective = today; expiration = today + 18 months.<br/>2. Save. | Reject (non-standard term). | P2 |
| TC-FR002-037 | BR-003 | Boundary | Cancel with approved reason succeeds | Active policy exists | 1. Cancel policy with reason "Vehicle/Property Sold". | Cancellation succeeds; status "Cancelled". | P2 |
| TC-FR002-038 | BR-003 | Negative | Cancel with non-approved reason rejected | Active policy exists | 1. Attempt cancel with reason "Lost interest". | Reject with validation error; status remains "Active". | P2 |
| TC-FR002-039 | BR-004 | Boundary | Duplicate VIN against active policy rejected | Active Auto policy for VIN "1HGCM82633A123456" | 1. Attempt to create new Auto policy with same VIN. | Reject "VIN already insured". | P1 |
| TC-FR002-040 | BR-004 | Boundary | Duplicate VIN against cancelled policy allowed | Cancelled Auto policy for VIN "1HGCM82633A123456"; no active policy for that VIN | 1. Create new Auto policy with VIN "1HGCM82633A123456". | Accept; new policy persisted. | P2 |
| TC-FR002-041 | BR-005 | Boundary | Auto coverage at minimum limit ($25,000) | Agent on Auto create form | 1. Set coverage limit = 25000. | Accept (at minimum). | P2 |
| TC-FR002-042 | BR-005 | Boundary | Auto coverage below minimum ($24,999) | Agent on Auto create form | 1. Set coverage limit = 24999. | Reject (below minimum). | P2 |
| TC-FR002-043 | BR-005 | Boundary | Auto coverage at maximum limit ($500,000) | Agent on Auto create form | 1. Set coverage limit = 500000. | Accept (at maximum). | P1 |
| TC-FR002-044 | BR-005 | Boundary | Auto coverage above maximum ($500,001) | Agent on Auto create form | 1. Set coverage limit = 500001. | Reject (above maximum). | P1 |
| TC-FR002-045 | BR-005 | Boundary | Home coverage at maximum limit ($2,000,000) | Agent on Home create form | 1. Set coverage limit = 2000000. | Accept (at maximum). | P1 |
| TC-FR002-046 | BR-005 | Boundary | Home coverage above maximum ($2,000,001) | Agent on Home create form | 1. Set coverage limit = 2000001. | Reject (above maximum). | P1 |
| TC-FR002-047 | BR-006 | Boundary | Premium override attempt rejected | Existing policy with premium 1250.00 | 1. PATCH /policies/{id} with premium=100.00. | API returns 400 or premium field is ignored; persisted premium remains 1250.00. | P1 |
| TC-FR002-048 | AC-005 | Exception | Persistence failure during create surfaces friendly error | Policy repository unavailable | 1. Submit a valid Auto policy. | UI shows non-technical error such as "Unable to save policy. Please try again."; no partial data persisted; failure logged. | P1 |
| TC-FR002-049 | AC-007 | Exception | DB connection drop during edit rolls back | Policy "POL-AUTO-20240115-001" being edited | 1. Drop DB connection mid-save. | Transaction rolls back; pre-edit values preserved; user sees generic error. | P2 |
| TC-FR002-050 | AC-001 | Security | Customer IDOR — cannot view another customer's policy | Customer A owns "POL-AUTO-20240115-001"; Customer B logged in | 1. Customer B issues GET /policies/POL-AUTO-20240115-001. | 403 Forbidden; response body does not leak policy data. | P1 |
| TC-FR002-051 | AC-005 | Security | RBAC — read-only role cannot create policies | User has POLICY_VIEWER only | 1. POST /policies with valid Auto payload. | 403 Forbidden; no policy created. | P1 |
| TC-FR002-052 | AC-006 | Security | XSS in property address / notes is sanitized | Agent on Home create form | 1. Submit Home policy with property address `<script>alert('xss')</script>`.<br/>2. Render policy detail page. | Persisted value is HTML-escaped; no script execution on render. | P1 |

## QA Review Checklist

### Step 1: Coverage Review
- [ ] All acceptance criteria (AC-001..AC-010) have at least one positive test case
- [ ] All required fields on Auto and Home policy creation have a "missing required field" negative test case
- [ ] All policy status values (Active, Pending, Cancelled, Expired) are exercised via filter / cancel / state-transition tests
- [ ] Security scenarios cover authentication (RBAC) and authorization (IDOR), plus input sanitization (XSS)
- [ ] Every business rule (BR-001..BR-006) has at least one explicit boundary or rule-enforcement test case
- [ ] Both sides of every boundary threshold (effective date ±, coverage limit min/max, duplicate VIN active vs. cancelled) are covered

### Step 2: Quality Review
- [ ] Each test case has a clear, single expected result
- [ ] Preconditions are specific and achievable (concrete VINs, policy numbers, roles)
- [ ] Steps are action-oriented (UI clicks or API verb + endpoint, not implementation-specific Java method calls)
- [ ] Test data is realistic and varied (different VINs, addresses, coverage types)

### Step 3: BDD Review
- [ ] Each scenario is independently runnable (Background covers shared login + navigation)
- [ ] Background steps apply to all scenarios in the file
- [ ] Step definitions can be reused across feature files (`policy_management.feature`, `policy_detail.feature`)
- [ ] Data tables / Scenario Outlines are used for multi-value inputs (boundary tables, missing-required-field tables)

### Step 4: Refinement Prompts
Use prompts of the form:

"Review the generated test cases in `docs/test-cases/FR-002-PolicyManagement-test-cases.md`. Identify gaps for AC-009 (claims tab pagination, sort order). Add 2 boundary tests for the deductible field. Rewrite TC-FR002-048 to specify the exact HTTP status returned by the persistence-failure path. Convert TC-FR002-015..023 to a single Scenario Outline with the missing-field column. Verify all test case IDs follow the TC-FR002-NNN pattern."
