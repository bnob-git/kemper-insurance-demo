# =============================================================================
# Feature: Claim Tracking
# Requirement: FR-003 Claim Submission - Claim list and detail view
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@claim @claim-tracking @regression
Feature: Claim Tracking
  As a Kemper Insurance agent
  I want to track and monitor the status of submitted insurance claims
  So that I can keep policyholders informed about their claims progress

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent navigates to the Claims section
    And the claims list page is displayed with existing claims

  # ---------------------------------------------------------------------------
  # Scenario 1: View all claims list
  # ---------------------------------------------------------------------------
  @smoke
  Scenario: Agent views the complete list of all claims
    Then the claims list should show at least 1 claims
    And the current URL should contain "/claims"

  # ---------------------------------------------------------------------------
  # Scenario 2: Filter claims by Open status
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters claims by Open status
    When the agent filters claims by status "Open"
    Then all displayed claims should have status "Open"

  # ---------------------------------------------------------------------------
  # Scenario 3: Filter claims by Denied status
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters claims by Denied status
    When the agent filters claims by status "Denied"
    Then all displayed claims should have status "Denied"

  # ---------------------------------------------------------------------------
  # Scenario 4: Filter claims by Approved status
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters claims by Approved status
    When the agent filters claims by status "Approved"
    Then all displayed claims should have status "Approved"

  # ---------------------------------------------------------------------------
  # Scenario 5: View claim detail
  # ---------------------------------------------------------------------------
  @claim-detail @smoke
  Scenario: Agent opens a claim to view full claim details
    Given a claim with number "CLM-2024-AUTO-00441" exists with status "Open"
    When the agent opens claim "CLM-2024-AUTO-00441"
    Then the claim detail page should show the correct claim information

  # ---------------------------------------------------------------------------
  # Scenario 6: Status history timeline progression
  # ---------------------------------------------------------------------------
  @status-history
  Scenario: Approved claim shows full status progression in timeline
    Given a claim with number "CLM-2024-HOME-00187" exists with status "Approved"
    When the agent opens claim "CLM-2024-HOME-00187"
    Then the status history timeline should show the progression from "Submitted" to "Approved"

  # ---------------------------------------------------------------------------
  # Scenario 7: Denied claim shows denial reason
  # ---------------------------------------------------------------------------
  @denied-claim @high-priority
  Scenario: Denied claim displays the denial reason code and explanation
    Given a denied claim "CLM-2023-AUTO-00892" exists with a denial reason
    When the agent opens claim "CLM-2023-AUTO-00892"
    Then the claim detail should display the denial reason
    And the denial reason code should be displayed

  # ---------------------------------------------------------------------------
  # Scenario 8: Clear filters reloads full claims list
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Clearing claim filters reloads the full unfiltered list
    When the agent filters claims by status "Open"
    And the agent clears all claim filters
    Then the claims list should show at least 1 claims
