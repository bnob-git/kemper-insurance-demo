# =============================================================================
# Feature: Claim Validation Rules
# Requirement: FR-003 Claim Submission (validation gaps)
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@claim @validation @regression
Feature: Claim Validation Rules
  As a Kemper Insurance agent
  I want the claim form to enforce business rules
  So that only valid claims are submitted

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent navigates to file a new claim

  @date-validation
  Scenario: Date of loss must fall within policy effective dates
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Test User    |
      | Phone | 312-555-0000 |
      | Email | test@test.com|
    And the agent proceeds to Step 2
    And the agent enters a date of loss before the policy effective date
    And the agent tries to proceed past Step 2
    Then a date validation error should indicate the date is outside the policy period

  @document-validation
  Scenario: Only approved document formats are accepted
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent fills in Step 1 and Step 2 with valid data
    And the agent proceeds to Step 3
    And the agent attempts to upload a file with an unsupported format
    Then a document format validation error should be displayed

  @police-report
  Scenario: Police report number is required when police report is filed
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent fills in Step 1 and Step 2 with valid data
    And the agent checks "Police Report Filed"
    And the agent leaves the police report number empty
    And the agent tries to proceed
    Then a validation error should be shown for the required field "Police Report Number"

  @damage-amount
  Scenario: Estimated damage amount must be a positive number
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Test User    |
      | Phone | 312-555-0000 |
      | Email | test@test.com|
    And the agent proceeds to Step 2
    And the agent enters "0" as the estimated damage amount
    And the agent tries to proceed past Step 2
    Then a validation error should indicate the damage amount must be greater than zero
