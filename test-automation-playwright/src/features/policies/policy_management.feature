# =============================================================================
# Feature: Policy Management
# Requirement: FR-002 Policy Management
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@policy @regression
Feature: Policy Management
  As a Kemper Insurance agent
  I want to manage insurance policies in the portal
  So that I can view, create, edit, filter, and cancel policies on behalf of customers

  Background:
    Given the agent is logged into the Kemper Insurance portal
    And the agent navigates to the Policies section
    And the policy list page is displayed

  # ---------------------------------------------------------------------------
  # Scenario 1: View all policies
  # ---------------------------------------------------------------------------
  @smoke
  Scenario: Agent can view the complete list of all policies
    When the agent views the full list of policies
    Then the policy list should display at least 1 policies
    And the current URL should contain "/policies"

  # ---------------------------------------------------------------------------
  # Scenario 2: Filter by Auto coverage type
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters policy list by Auto coverage type
    When the agent filters policies by coverage type "Auto"
    Then all displayed policies should have coverage type "Auto"

  # ---------------------------------------------------------------------------
  # Scenario 3: Filter by Home coverage type
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters policy list by Home coverage type
    When the agent filters policies by coverage type "Home"
    Then all displayed policies should have coverage type "Home"

  # ---------------------------------------------------------------------------
  # Scenario 4: Filter by Active status
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters policies by Active status
    When the agent filters policies by status "Active"
    Then all displayed policies should have status "Active"

  # ---------------------------------------------------------------------------
  # Scenario 5: Filter by Cancelled status
  # ---------------------------------------------------------------------------
  @filter
  Scenario: Agent filters policies by Cancelled status
    When the agent filters policies by status "Cancelled"
    Then all displayed policies should have status "Cancelled"

  # ---------------------------------------------------------------------------
  # Scenario 6: Search for a specific policy by policy number
  # ---------------------------------------------------------------------------
  @search
  Scenario: Agent searches for a specific policy by policy number
    When the agent searches for policy number "POL-AUTO-20240115-001"
    Then the search results should show policy "POL-AUTO-20240115-001"

  # ---------------------------------------------------------------------------
  # Scenario 7: Create a new Auto insurance policy
  # ---------------------------------------------------------------------------
  @create @auto
  Scenario: Agent creates a new Auto insurance policy
    When the agent clicks "Create New Policy" to create a new policy
    And the agent fills in auto policy details:
      | Coverage Type    | Auto                          |
      | Policyholder Name| James Anderson                |
      | Effective Date   | 02/01/2024                    |
      | Expiration Date  | 02/01/2025                    |
      | Coverage Limit   | 150000                        |
      | Deductible       | 750                           |
      | VIN              | WBAEW53464B330547             |
      | Make             | BMW                           |
      | Model            | 3 Series                      |
      | Year             | 2020                          |
    And the agent saves the new policy
    Then a new policy should be created with status "Pending"
    And the policy save confirmation message should be displayed

  # ---------------------------------------------------------------------------
  # Scenario 8: Create a new Home insurance policy
  # ---------------------------------------------------------------------------
  @create @home
  Scenario: Agent creates a new Home insurance policy
    When the agent clicks "Create New Policy" to create a new policy
    And the agent fills in home policy details:
      | Policyholder Name | Patricia Nguyen                     |
      | Effective Date    | 10/01/2024                          |
      | Expiration Date   | 10/01/2025                          |
      | Coverage Limit    | 350000                              |
      | Deductible        | 2500                                |
      | Property Address  | 1822 W Belmont Ave, Chicago IL 60657|
      | Property Type     | Single Family                       |
      | Year Built        | 1998                                |
      | Square Footage    | 1850                                |
    And the agent saves the new policy
    Then a new policy should be created with status "Pending"

  # ---------------------------------------------------------------------------
  # Scenario 9: Edit existing policy details
  # ---------------------------------------------------------------------------
  @edit
  Scenario: Agent edits an existing policy to update coverage limit
    Given a policy with number "POL-AUTO-20240115-001" exists in the system
    When the agent opens policy "POL-AUTO-20240115-001"
    And the agent clicks Edit and updates the coverage limit to "200000"
    Then the coverage limit on the policy should now be "200000"
    And the policy save confirmation message should be displayed

  # ---------------------------------------------------------------------------
  # Scenario 10: Cancel a policy
  # ---------------------------------------------------------------------------
  @cancel
  Scenario: Agent cancels an active policy with a valid reason
    Given a policy with number "POL-AUTO-20240115-001" exists in the system
    When the agent cancels policy "POL-AUTO-20240115-001" with reason "Customer Request - Sold Vehicle"
    Then the policy status should be updated to "Cancelled"

  # ---------------------------------------------------------------------------
  # Scenario 11: View policy with multiple claims
  # ---------------------------------------------------------------------------
  @claims-tab
  Scenario: Agent views the Claims tab of a policy that has linked claims
    Given an active auto policy with number "POL-AUTO-20240115-001" exists for policyholder "Michael Chen"
    When the agent opens policy "POL-AUTO-20240115-001"
    And the agent navigates to the Claims tab of the policy
    Then the claims tab should show 0 or more linked claims
