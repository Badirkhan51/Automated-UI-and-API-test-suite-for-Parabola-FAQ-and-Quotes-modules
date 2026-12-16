@UI @Smoke @UiSmoke
Feature: Parabola UI test scenarios (BDD)

  @UiSmoke @Smoke @UI
  Scenario: Home page loads without login
    Given user opens the home page without login
    Then home page content should be visible

  @UiSmoke @Smoke @UI
  Scenario: Admin quotes section opens
    Given user opens quotes section in admin panel
    Then quotes section content should be visible

  @UiSmoke @Smoke @UI
  Scenario: Admin FAQ section opens
    Given user opens FAQ section in admin panel
    Then FAQ section content should be visible