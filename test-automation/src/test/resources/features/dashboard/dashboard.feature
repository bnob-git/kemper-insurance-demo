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
  # Scenario 9: Renewal alert banner
  # ---------------------------------------------------------------------------
  @renewal-alert
  Scenario: Dashboard displays renewal alert banner when policies are expiring
    Then the renewal alert banner should be displayed

  # ---------------------------------------------------------------------------
  # Scenario 10: Notifications panel
  # ---------------------------------------------------------------------------
  @notifications
  Scenario: Dashboard notifications panel is visible
    Then the notifications panel should display at least 0 notifications
