# =============================================================================
# Feature: Dashboard
# Requirement: FR-004 Dashboard
# Author: Kemper Insurance QA Automation Team
# =============================================================================

@dashboard @smoke @regression
Feature: Dashboard
  As a Kemper Insurance portal user
  I want to see an informative dashboard after logging in
  So that I can quickly understand my policy and claim status at a glance

  Background:
    Given the user is on the Kemper Insurance login page
    When the user submits the login form with email "sarah.johnson@kemper-agent.com" and password "Agent@Secure2024!"
    Then the user should be redirected to the dashboard

  # ---------------------------------------------------------------------------
  # Scenario 1: Dashboard loads with correct policy summary
  # ---------------------------------------------------------------------------
  @smoke
  Scenario: Dashboard loads successfully with policy summary section
    Then the dashboard should load successfully
    And the dashboard policy summary should show "5" active policies

  # ---------------------------------------------------------------------------
  # Scenario 2: Dashboard shows recent claims activity
  # ---------------------------------------------------------------------------
  @smoke
  Scenario: Dashboard shows the recent claims activity feed
    Then the dashboard should display recent claims activity

  # ---------------------------------------------------------------------------
  # Scenario 3: Dashboard quick link - File New Claim
  # ---------------------------------------------------------------------------
  @quick-links @smoke
  Scenario: Dashboard "File a New Claim" quick link navigates to claim form
    Then the quick action link "File a New Claim" should navigate to the correct page

  # ---------------------------------------------------------------------------
  # Scenario 4: Dashboard quick link - View All Policies
  # ---------------------------------------------------------------------------
  @quick-links
  Scenario: Dashboard "View All Policies" quick link navigates to policy list
    Then the quick action link "View All Policies" should navigate to the correct page

  # ---------------------------------------------------------------------------
  # Scenario 5: Dashboard quick link - View All Claims
  # ---------------------------------------------------------------------------
  @quick-links
  Scenario: Dashboard "View All Claims" quick link navigates to claims list
    Then the quick action link "View All Claims" should navigate to the correct page

  # ---------------------------------------------------------------------------
  # Scenario 6: Dashboard shows correct premium totals
  # ---------------------------------------------------------------------------
  @premium-display
  Scenario: Dashboard displays total premium amount with dollar formatting
    Then the total premium amount should be displayed on the dashboard

  # ---------------------------------------------------------------------------
  # Scenario 7: Dashboard breadcrumb shows correct location
  # ---------------------------------------------------------------------------
  @navigation
  Scenario: Dashboard breadcrumb indicates user is on the Dashboard
    Then the breadcrumb should show "Dashboard"
    And the current URL should contain "/dashboard"

  # ---------------------------------------------------------------------------
  # Scenario 8: Dashboard welcome message personalization
  # ---------------------------------------------------------------------------
  @personalization
  Scenario: Dashboard welcome message includes the logged-in user's first name
    Then the dashboard should load successfully
    And the dashboard should display a welcome message for "Sarah"

  # ---------------------------------------------------------------------------
  # Scenario 9: Renewal alert banner displayed (Gap: AC-007)
  # ---------------------------------------------------------------------------
  @renewal-alert @tc-fr004-023
  Scenario: Renewal alert banner appears when policies expire within 30 days
    Given the agent has policies expiring within 30 days
    Then a yellow renewal alert banner should be displayed
    And the renewal alert should contain the text "expiring within the next 30 days"
    And the renewal alert should contain a "Renew Now" link

  # ---------------------------------------------------------------------------
  # Scenario 10: Notifications panel displays unread notifications (Gap: AC-008)
  # ---------------------------------------------------------------------------
  @notifications @tc-fr004-028
  Scenario: Notifications panel displays 3 most recent unread notifications
    Then the notifications panel should display at most 3 unread notifications
    And each notification should be clickable and navigate to the relevant page

  # ---------------------------------------------------------------------------
  # Scenario 11: Policy count tiles - Pending, Expired, Renewals Due (Gap: AC-003)
  # ---------------------------------------------------------------------------
  @policy-summary @tc-fr004-007
  Scenario: Dashboard policy summary shows all four count tiles
    Then the dashboard policy summary should show the "Active Policies" count tile
    And the dashboard policy summary should show the "Pending Policies" count tile
    And the dashboard policy summary should show the "Expired Policies" count tile
    And the dashboard policy summary should show the "Renewals Due" count tile

  # ---------------------------------------------------------------------------
  # Scenario 12: Count tile navigation (Gap: AC-003)
  # ---------------------------------------------------------------------------
  @policy-summary @navigation @tc-fr004-010
  Scenario: Clicking Active Policies tile navigates to filtered policy list
    When the user clicks the "Active Policies" count tile
    Then the user should be navigated to the policy list page
    And the policy list should be filtered by status "Active"

  # ---------------------------------------------------------------------------
  # Scenario 13: Make a Payment quick action (Gap: AC-006)
  # ---------------------------------------------------------------------------
  @quick-links @tc-fr004-021
  Scenario: Dashboard "Make a Payment" quick link navigates to payments page
    Then the quick action link "Make a Payment" should navigate to the correct page

  # ---------------------------------------------------------------------------
  # Scenario 14: Request ID Card quick action (Gap: AC-006)
  # ---------------------------------------------------------------------------
  @quick-links @tc-fr004-022
  Scenario: Dashboard "Request ID Card" quick link navigates to documents page
    Then the quick action link "Request ID Card" should navigate to the correct page

  # ---------------------------------------------------------------------------
  # Scenario 15: Widget graceful error on API timeout (Gap: BR-002)
  # ---------------------------------------------------------------------------
  @exception @tc-fr004-037
  Scenario: Widget shows graceful error when API times out
    Given the policy summary API is unavailable
    Then the policy summary widget should display "Unable to load policy summary"
    And the widget should display a "Retry" button
    And the rest of the dashboard should remain functional

  # ---------------------------------------------------------------------------
  # Scenario 16: Customer no-policy onboarding prompt (Gap: Customer-specific)
  # ---------------------------------------------------------------------------
  @customer @tc-fr004-035
  Scenario: Customer with no policies sees onboarding prompt
    Given the user is on the Kemper Insurance login page
    When the user submits the login form with email "new.customer@gmail.com" and password "NewCustomer@2024!"
    Then the user should be redirected to the dashboard
    And the dashboard should display "Get started — get a free insurance quote today."

  # ---------------------------------------------------------------------------
  # Scenario 17: Unauthenticated user cannot access dashboard (Gap: Security)
  # ---------------------------------------------------------------------------
  @security @tc-fr004-045
  Scenario: Unauthenticated user is redirected away from dashboard
    Given the user is not authenticated
    When the user attempts to navigate directly to "/dashboard"
    Then the user should be redirected to the login page
