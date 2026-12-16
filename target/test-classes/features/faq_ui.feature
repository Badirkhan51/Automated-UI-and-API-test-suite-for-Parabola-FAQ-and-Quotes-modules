@FAQ @UI
# Tez-tez verilən suallar (FAQ) bölməsi — UI testləri
Feature: Parabola Admin FAQ Module UI Automation
  As an admin user
  I want to manage FAQ entries on the Parabola admin panel
  So that learners can find clear answers to common questions

  Background:
    # Hər testdən əvvəl admin girişi və /admin?section=home-faq səhifəsinə keçid
    Given the admin user is logged in to Parabola admin panel
    And navigates to the FAQ section at "/admin?section=home-faq"

  @Smoke @Positive @TC-F-01
  # TC-F-01: FAQ bölməsinin və əlavə etmə funksiyasının yüklənməsi
  Scenario: Verify FAQ section loads successfully
    Then the FAQ management list or container should be visible
    And the Add FAQ action should be available

  @Positive @TC-F-02
  # TC-F-02: Düzgün sual və cavabla yeni FAQ elementinin yaradılması
  Scenario: Create a new FAQ item with valid question and answer
    When the admin opens the Add FAQ form
    And enters question "How are exam results calculated?" and answer "Results are calculated automatically after submission."
    And submits the FAQ form
    Then a success notification should appear
    And the FAQ question "How are exam results calculated?" should appear in the FAQ list

  @Negative @TC-F-03
  # TC-F-03: Sual sahəsi boş olduqda FAQ-ın yadda saxlanmasının qarşısının alınması
  Scenario: Prevent saving FAQ when question is empty
    When the admin opens the Add FAQ form
    And enters question "" and answer "Answer without a question."
    And submits the FAQ form
    Then a validation error message should be displayed

  @Negative @TC-F-04
  # TC-F-04: Cavab sahəsi boş olduqda FAQ-ın yadda saxlanmasının qarşısının alınması
  Scenario: Prevent saving FAQ when answer is empty
    When the admin opens the Add FAQ form
    And enters question "Can I retake the mock exam?" and answer ""
    And submits the FAQ form
    Then a validation error message should be displayed

  @Positive @TC-F-05
  # TC-F-05: Mövcud FAQ sualını və cavabını yeniləmək
  Scenario: Update an existing FAQ question and answer
    Given an FAQ with question "How are exam results calculated?" exists in the list
    When the admin updates the FAQ question to "When are official exam results published?" and answer to "Results are published within 24 hours."
    And saves the FAQ changes
    Then a success notification should appear
    And the updated FAQ question "When are official exam results published?" should be visible

  @Positive @TC-F-06
  # TC-F-06: Mövcud FAQ elementini silmək
  Scenario: Delete an existing FAQ item
    Given an FAQ with question "When are official exam results published?" exists in the list
    When the admin deletes the FAQ item and confirms deletion
    Then a success notification should appear
    And the FAQ question "When are official exam results published?" should not be visible

  @Positive @TC-F-07
  # TC-F-07: FAQ elementini açıb-bağlamaq (expand/collapse) və cavabı görmək
  Scenario: Expand an FAQ item in the list to view its answer
    Given at least one FAQ item exists in the list
    When the admin toggles the FAQ item to expand details
    Then the answer text for that FAQ item should be visible

  @Boundary @TC-F-08
  # TC-F-08: Müsbət və mənfi hallarda FAQ sahələrinin yoxlanılması
  Scenario Outline: Validate FAQ inputs across positive and negative cases
    When the admin opens the Add FAQ form
    And enters question "<question>" and answer "<answer>"
    And submits the FAQ form
    Then the FAQ creation outcome should be "<outcome>"

    Examples:
      | question                               | answer                                   | outcome |
      | What is the exam duration?             | The exam lasts 90 minutes.               | success |
      | Is calculator allowed?                 | Only scientific calculator is allowed.   | success |
      |                                        | Missing question text                    | error   |
      | Missing answer question?               |                                          | error   |

  @UI @Layout @TC-F-09
  # TC-F-09: FAQ URL ünvanının və Add FAQ düyməsinin yoxlanılması
  Scenario: Verify FAQ page navigation and action controls
    Then the current URL should contain "section=home-faq"
    And the Add FAQ button should be visible and clickable