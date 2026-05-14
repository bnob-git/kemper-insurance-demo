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

  # ---------------------------------------------------------------------------
  # Scenario 6: Adjuster login (Gap: AC-001/AC-003)
  # ---------------------------------------------------------------------------
  @regression @adjuster @tc-fr001-004
  Scenario: Successful login with valid adjuster credentials
    Given a valid adjuster account exists with email "james.smith@kemper-adjuster.com"
    When the user enters email "james.smith@kemper-adjuster.com" and password "Adjuster@Secure2024!"
    And the user clicks the Sign In button
    Then the user should be redirected to the dashboard
    And the dashboard should display a welcome message for "James"
    And the user should see their role as "Adjuster" in the navigation bar

  # ---------------------------------------------------------------------------
  # Scenario 7: Logout invalidates session (Gap: AC-010)
  # ---------------------------------------------------------------------------
  @regression @logout @tc-fr001-022
  Scenario: Clicking Logout redirects to login page and invalidates session
    Given a valid agent account exists with email "sarah.johnson@kemper-agent.com"
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user is on the dashboard
    And the user clicks the Log Out button
    Then the user should be redirected to the login page
    And the current URL should contain "/login"

  # ---------------------------------------------------------------------------
  # Scenario 8: Back button after logout does not restore access (Gap: AC-010)
  # ---------------------------------------------------------------------------
  @regression @logout @security @tc-fr001-023
  Scenario: Browser back button after logout does not restore dashboard access
    Given a valid agent account exists with email "sarah.johnson@kemper-agent.com"
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user is on the dashboard
    And the user clicks the Log Out button
    And the user presses the browser back button
    Then the user should be redirected to the login page
    And the user should not see the dashboard content
