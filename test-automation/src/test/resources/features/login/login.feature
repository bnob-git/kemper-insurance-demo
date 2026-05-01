# =============================================================================
# Feature: Login - Valid Credentials
# Requirement: FR-001 Authentication
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@login @authentication @smoke
Feature: Login with Valid Credentials
  As a Kemper Insurance portal user
  I want to be able to log in with my valid credentials
  So that I can access my insurance policies and claims

  Background:
    Given the user is on the Kemper Insurance login page

  # ---------------------------------------------------------------------------
  # Scenario 1: Agent login
  # ---------------------------------------------------------------------------
  @smoke @agent
  Scenario: Successful login with valid agent credentials
    Given a valid agent account exists with email "sarah.johnson@kemper-agent.com"
    When the user enters email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard
    And the dashboard should display a welcome message for "Sarah"
    And the user should see their role as "Agent" in the navigation bar

  # ---------------------------------------------------------------------------
  # Scenario 2: Customer login
  # ---------------------------------------------------------------------------
  @smoke @customer
  Scenario: Successful login with valid customer credentials
    Given a valid customer account exists with email "michael.chen@gmail.com"
    When the user enters email "michael.chen@gmail.com" and password "Customer@Pass2024#"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard
    And the dashboard should display a welcome message for "Michael"
    And the user should see their role as "Customer" in the navigation bar

  # ---------------------------------------------------------------------------
  # Scenario 3: Admin login
  # ---------------------------------------------------------------------------
  @regression @admin
  Scenario: Successful login with admin credentials
    When the user enters email "admin@kemper.com" and password "Admin@KemperIT2024$"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard
    And the user should see their role as "Admin" in the navigation bar

  # ---------------------------------------------------------------------------
  # Scenario 4: Session persistence after page refresh
  # ---------------------------------------------------------------------------
  @regression @session
  Scenario: Session persists after page refresh
    Given a valid agent account exists with email "sarah.johnson@kemper-agent.com"
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user is on the dashboard
    And the user refreshes the page
    Then the user should still be logged in after page refresh

  # ---------------------------------------------------------------------------
  # Scenario 5: Correct page title after login
  # ---------------------------------------------------------------------------
  @regression
  Scenario: Page title reflects Kemper Insurance portal after login
    When the user enters email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user clicks the Sign In button
    Then the page title should contain "Kemper Insurance"
    And the current URL should contain "/dashboard"
