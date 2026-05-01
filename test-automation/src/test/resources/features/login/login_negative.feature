# =============================================================================
# Feature: Login - Negative Scenarios
# Requirement: FR-001 Authentication - Error handling and lockout
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@login @authentication @negative @regression
Feature: Login Negative Scenarios
  As the Kemper Insurance portal security system
  I want to prevent unauthorized access attempts
  So that customer data remains secure

  Background:
    Given the user is on the Kemper Insurance login page

  # ---------------------------------------------------------------------------
  # Scenario 1: Invalid password for existing account
  # ---------------------------------------------------------------------------
  @invalid-credentials
  Scenario: Login attempt with incorrect password shows error message
    When the user enters email "sarah.johnson@kemper-agent.com" and password "WrongPassword@999"
    And the user clicks the Sign In button
    Then an error message "Invalid email or password" should be displayed
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 2: Non-existent email address
  # ---------------------------------------------------------------------------
  @invalid-credentials
  Scenario: Login attempt with non-existent email address shows error
    When the user enters email "notauser@doesnotexist.com" and password "SomePassword123!"
    And the user clicks the Sign In button
    Then an error message "Invalid email or password" should be displayed
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 3: Empty email field
  # ---------------------------------------------------------------------------
  @field-validation
  Scenario: Submitting login form with empty email shows validation error
    When the user leaves the email field empty
    And the user enters an invalid password "SomePassword"
    And the user submits the login form with empty fields
    Then a validation error should appear for the email field
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 4: Empty password field
  # ---------------------------------------------------------------------------
  @field-validation
  Scenario: Submitting login form with empty password shows validation error
    When the user enters email "sarah.johnson@kemper-agent.com" and password ""
    And the user submits the login form with empty fields
    Then a validation error should appear for the password field
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 5: Both fields empty
  # ---------------------------------------------------------------------------
  @field-validation
  Scenario: Submitting completely empty login form shows both field validation errors
    When the user submits the login form with empty fields
    Then a validation error should appear for the email field
    And a validation error should appear for the password field
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 6: Remaining attempts warning before lockout
  # ---------------------------------------------------------------------------
  @lockout @security
  Scenario: Warning message shows remaining login attempts after failed attempts
    When the user has failed login 3 times
    And the user enters email "lockout.test@kemper.com" and password "AnotherWrongPass"
    And the user clicks the Sign In button
    Then the remaining attempts warning should indicate 1 attempts remaining

  # ---------------------------------------------------------------------------
  # Scenario 7: Account lockout after 5 failed attempts
  # ---------------------------------------------------------------------------
  @lockout @security @high-priority
  Scenario: Account is locked after 5 consecutive failed login attempts
    When the user has failed login 4 times
    And the user makes one more failed login attempt
    Then the account lockout message should be displayed
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 8: SQL injection attempt is safely handled
  # ---------------------------------------------------------------------------
  @security
  Scenario: SQL injection in login fields is safely rejected
    When the user enters email "admin'--" and password "' OR '1'='1"
    And the user clicks the Sign In button
    Then an error message "Invalid email or password" should be displayed
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 9: Customer cannot access agent-only pages (Gap: AC-003)
  # ---------------------------------------------------------------------------
  @security @role-access @tc-fr001-008
  Scenario: Customer cannot access agent-only policy creation page
    Given a valid customer account exists with email "michael.chen@gmail.com"
    When the user enters email "michael.chen@gmail.com" and password "Customer@Pass2024#"
    And the user clicks the Sign In button
    And the user attempts to navigate to the policy creation page
    Then access should be denied to the policy creation page
    And the user should see an unauthorized access message

  # ---------------------------------------------------------------------------
  # Scenario 10: XSS payload in login fields is rejected (Gap: Security)
  # ---------------------------------------------------------------------------
  @security @xss @tc-fr001-038
  Scenario: XSS payload in email field is safely rejected
    When the user enters email "<script>alert('xss')</script>" and password "SomePassword123!"
    And the user clicks the Sign In button
    Then an error message "Invalid email or password" should be displayed
    And the user should remain on the login page

  # ---------------------------------------------------------------------------
  # Scenario 11: Login when authentication service is unavailable (Gap: Exception)
  # ---------------------------------------------------------------------------
  @exception @tc-fr001-034
  Scenario: Login attempt shows error when authentication service is unavailable
    Given the authentication service is unavailable
    When the user enters email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    And the user clicks the Sign In button
    Then a service unavailable error message should be displayed
    And the user should remain on the login page
