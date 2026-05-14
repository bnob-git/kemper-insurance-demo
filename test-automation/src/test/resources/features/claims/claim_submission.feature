# =============================================================================
# Feature: Claim Submission
# Requirement: FR-003 Claim Submission
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@claim @claim-submission @regression
Feature: Claim Submission
  As a Kemper Insurance agent
  I want to file insurance claims on behalf of policyholders
  So that customers can receive compensation for covered losses

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent navigates to file a new claim

  # ---------------------------------------------------------------------------
  # Scenario 1: Submit a new auto (collision) claim
  # ---------------------------------------------------------------------------
  @smoke @auto-claim
  Scenario: Agent successfully submits a new auto collision claim
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Michael Chen              |
      | Phone | 773-555-0202              |
      | Email | michael.chen@gmail.com    |
    And the agent proceeds to Step 2
    And the agent enters incident details:
      | Date of Loss     | 01/28/2024                                         |
      | Time of Loss     | 14:35                                              |
      | Location         | Michigan Ave & E Wacker Dr, Chicago, IL 60601      |
      | Description      | Vehicle rear-ended at a stoplight. Damage to bumper and trunk. |
      | Estimated Damage | 4500                                               |
    And the agent proceeds to Step 3
    And the agent proceeds to Step 4
    And the agent reviews the claim summary and submits
    Then the claim should be submitted successfully
    And a unique claim number should be generated
    And the confirmation should display the claim number

  # ---------------------------------------------------------------------------
  # Scenario 2: Submit a new home (water damage) claim
  # ---------------------------------------------------------------------------
  @home-claim
  Scenario: Agent successfully submits a new home water damage claim
    When the agent selects policy "POL-HOME-20231001-042" for the claim
    And the agent selects claim type "Home" and sub-type "Water Damage"
    And the agent enters claimant details:
      | Name  | Patricia Nguyen             |
      | Phone | 312-555-0303                |
      | Email | patricia.nguyen@email.com   |
    And the agent proceeds to Step 2
    And the agent enters incident details:
      | Date of Loss     | 12/15/2023                                                   |
      | Time of Loss     | 02:00                                                        |
      | Location         | 1822 W Belmont Ave, Chicago, IL 60657                        |
      | Description      | Burst pipe in second floor bathroom. Water damage to ceiling and walls. |
      | Estimated Damage | 18500                                                        |
    And the agent proceeds to Step 3
    And the agent proceeds to Step 4
    And the agent reviews the claim summary and submits
    Then the claim should be submitted successfully
    And a unique claim number should be generated

  # ---------------------------------------------------------------------------
  # Scenario 3: Required fields validation - empty Step 1 form
  # ---------------------------------------------------------------------------
  @validation
  Scenario: Claim form displays validation errors when required Step 1 fields are empty
    When the agent clicks Next without filling required fields
    Then a validation error should be shown for the required field "Policy Number"

  # ---------------------------------------------------------------------------
  # Scenario 4: Date of loss cannot be a future date
  # ---------------------------------------------------------------------------
  @validation @date-validation
  Scenario: System prevents claim submission when date of loss is in the future
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Michael Chen           |
      | Phone | 773-555-0202           |
      | Email | michael.chen@gmail.com |
    And the agent proceeds to Step 2
    And the agent enters tomorrow's date as the date of loss
    And the agent tries to proceed past Step 2 with a future date of loss
    Then a date validation error should indicate that the date of loss cannot be in the future

  # ---------------------------------------------------------------------------
  # Scenario 5: Attach supporting document to claim
  # ---------------------------------------------------------------------------
  @document-upload
  Scenario: Agent attaches a supporting document to a claim
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Michael Chen           |
      | Phone | 773-555-0202           |
      | Email | michael.chen@gmail.com |
    And the agent proceeds to Step 2
    And the agent enters incident details:
      | Date of Loss     | 01/28/2024                        |
      | Time of Loss     | 10:00                             |
      | Location         | Chicago, IL                       |
      | Description      | Vehicle damage from parking lot.  |
      | Estimated Damage | 1500                              |
    And the agent proceeds to Step 3
    And the agent uploads a supporting document
    Then the document should appear in the uploaded documents list

  # ---------------------------------------------------------------------------
  # Scenario 6: Claim number is generated and matches expected format
  # ---------------------------------------------------------------------------
  @claim-number
  Scenario: Submitted claim receives a system-generated claim number in the correct format
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Comprehensive"
    And the agent enters claimant details:
      | Name  | Michael Chen           |
      | Phone | 773-555-0202           |
      | Email | michael.chen@gmail.com |
    And the agent proceeds to Step 2
    And the agent enters incident details:
      | Date of Loss     | 02/10/2024                     |
      | Time of Loss     | 08:00                          |
      | Location         | Grant Park, Chicago, IL 60601  |
      | Description      | Hailstorm damaged vehicle roof and hood. |
      | Estimated Damage | 3200                           |
    And the agent proceeds to Step 3
    And the agent proceeds to Step 4
    And the agent reviews the claim summary and submits
    Then the claim should be submitted successfully
    And a unique claim number should be generated

  # ---------------------------------------------------------------------------
  # Scenario 7: Wizard enforces sequential navigation (Gap: AC-003)
  # ---------------------------------------------------------------------------
  @validation @wizard @tc-fr003-008
  Scenario: Agent cannot skip wizard steps without completing prior steps
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent attempts to navigate directly to Step 3
    Then the agent should remain on Step 1
    And a validation message should indicate required fields must be completed

  # ---------------------------------------------------------------------------
  # Scenario 8: Date of loss outside policy dates rejected (Gap: AC-006)
  # ---------------------------------------------------------------------------
  @validation @date-validation @tc-fr003-020
  Scenario: System rejects claim when date of loss is before policy effective date
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Michael Chen           |
      | Phone | 773-555-0202           |
      | Email | michael.chen@gmail.com |
    And the agent proceeds to Step 2
    And the agent enters a date of loss before the policy effective date
    And the agent tries to proceed past Step 2
    Then a date validation error should indicate the date of loss is outside policy coverage period

  # ---------------------------------------------------------------------------
  # Scenario 9: Unsupported file format rejected (Gap: AC-007)
  # ---------------------------------------------------------------------------
  @document-upload @negative @tc-fr003-027
  Scenario: System rejects unsupported file format during document upload
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent selects claim type "Auto" and sub-type "Collision"
    And the agent enters claimant details:
      | Name  | Michael Chen           |
      | Phone | 773-555-0202           |
      | Email | michael.chen@gmail.com |
    And the agent proceeds to Step 2
    And the agent enters incident details:
      | Date of Loss     | 01/28/2024          |
      | Time of Loss     | 10:00               |
      | Location         | Chicago, IL         |
      | Description      | Vehicle damage.     |
      | Estimated Damage | 2000                |
    And the agent proceeds to Step 3
    And the agent attempts to upload a file with format ".exe"
    Then the upload should be rejected with an unsupported format error

  # ---------------------------------------------------------------------------
  # Scenario 10: Access claim form from Dashboard quick link (Gap: AC-001)
  # ---------------------------------------------------------------------------
  @navigation @tc-fr003-001
  Scenario: Agent accesses claim form from Dashboard "File a New Claim" quick link
    Given the agent is on the dashboard
    When the agent clicks the "File a New Claim" quick action link
    Then the claim submission wizard should be displayed
    And the current URL should contain "/claims/new"

  # ---------------------------------------------------------------------------
  # Scenario 11: Claim submission when backend unavailable (Gap: Exception)
  # ---------------------------------------------------------------------------
  @exception @tc-fr003-048
  Scenario: Claim submission shows error when backend service is unavailable
    Given the backend claims service is unavailable
    When the agent selects policy "POL-AUTO-20240115-001" for the claim
    And the agent completes all wizard steps with valid data
    And the agent reviews the claim summary and submits
    Then a service unavailable error message should be displayed
    And the form data should be preserved so the agent does not lose their input

  # ---------------------------------------------------------------------------
  # Scenario 12: Unauthenticated user cannot submit claims (Gap: Security)
  # ---------------------------------------------------------------------------
  @security @tc-fr003-051
  Scenario: Unauthenticated user cannot access claim submission API
    Given the user is not authenticated
    When the user attempts to access the claim submission endpoint directly
    Then the request should be rejected with a 401 Unauthorized response
