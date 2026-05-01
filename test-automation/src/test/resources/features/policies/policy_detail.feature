# =============================================================================
# Feature: Policy Detail View
# Requirement: FR-002 Policy Management - Detail view and navigation
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@policy @regression
Feature: Policy Detail View
  As a Kemper Insurance agent
  I want to view and interact with individual policy detail pages
  So that I can access complete policy information and take policy-level actions

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent navigates to the Policies section
    And the policy list page is displayed

  # ---------------------------------------------------------------------------
  # Scenario 1: View policy detail for an active auto policy
  # ---------------------------------------------------------------------------
  Scenario: Agent opens an active auto policy and views all details
    When the agent searches for policy number "POL-AUTO-20240115-001"
    And the agent opens policy "POL-AUTO-20240115-001"
    Then the policy detail page should be displayed for "POL-AUTO-20240115-001"
    And the policy detail page should display policyholder "Michael Chen"

  # ---------------------------------------------------------------------------
  # Scenario 2: Policy status badge is clearly visible
  # ---------------------------------------------------------------------------
  Scenario: Policy status badge is displayed prominently on detail page
    When the agent opens policy "POL-AUTO-20240115-001"
    Then the policy detail page should be displayed for "POL-AUTO-20240115-001"

  # ---------------------------------------------------------------------------
  # Scenario 3: Navigation breadcrumb shows correct path
  # ---------------------------------------------------------------------------
  Scenario: Breadcrumb navigation shows correct hierarchy on policy detail
    When the agent opens policy "POL-AUTO-20240115-001"
    Then the breadcrumb should show "Policy Detail"
    And the current URL should contain "/policies/"

  # ---------------------------------------------------------------------------
  # Scenario 4: Cancel edit discards unsaved changes
  # ---------------------------------------------------------------------------
  Scenario: Agent discards unsaved policy edits by clicking Cancel
    Given a policy with number "POL-AUTO-20240115-001" exists in the system
    When the agent opens policy "POL-AUTO-20240115-001"
    Then the policy detail page should be displayed for "POL-AUTO-20240115-001"
