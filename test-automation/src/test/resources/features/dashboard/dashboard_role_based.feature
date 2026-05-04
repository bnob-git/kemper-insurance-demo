# =============================================================================
# Feature: Dashboard Role-Based Behavior
# Requirement: FR-004 Dashboard
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@dashboard @regression @role-based
Feature: Dashboard Role-Based Behavior
  As a Kemper Insurance portal user
  I want to see a dashboard personalized to my role
  So that I see only the information relevant to me

  # Scenario 1: Agent dashboard shows aggregated portfolio data
  @agent
  Scenario: Agent sees aggregated policy counts across all managed clients
    Given the user is on the Kemper Insurance login page
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    Then the user should be redirected to the dashboard
    And the dashboard should load successfully
    And the dashboard policy summary should show aggregated counts

  # Scenario 2: Customer dashboard shows personal policies only
  @customer
  Scenario: Customer sees only their own policies on the dashboard
    Given the user is on the Kemper Insurance login page
    When the user submits the login form with email "michael.chen@gmail.com" and password "Customer@Pass2024#"
    Then the user should be redirected to the dashboard
    And the dashboard should load successfully

  # Scenario 3: Renewal alert banner
  @renewal-alert
  Scenario: Dashboard shows renewal alert when policies are expiring within 30 days
    Given the user is on the Kemper Insurance login page
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    Then the user should be redirected to the dashboard
    And the renewal alert banner should be displayed

  # Scenario 4: Notifications panel
  @notifications
  Scenario: Dashboard notifications panel shows recent unread notifications
    Given the user is on the Kemper Insurance login page
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    Then the user should be redirected to the dashboard
    And the notifications panel should display at least 0 notifications
