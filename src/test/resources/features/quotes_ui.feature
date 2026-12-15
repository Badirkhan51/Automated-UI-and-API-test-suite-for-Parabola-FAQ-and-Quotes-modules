@Quotes @UI
# Sitatlar (Quotes) bölməsi — UI testləri
Feature: Parabola Admin Quotes Module UI Automation
  As an admin user
  I want to manage quotes on the Parabola admin panel
  So that accurate quotes are displayed on the platform

  Background:
    # Hər testdən əvvəl admin girişi və /admin?section=quotes səhifəsinə keçid
    Given the admin user is logged in to Parabola admin panel
    And navigates to the Quotes section at "/admin?section=quotes"

  @Smoke @Positive @TC-Q-01
  # TC-Q-01: Sitatlar cədvəlinin və ən azı bir sətrin görünməsi
  Scenario: Verify Quotes section loads with existing quotes list
    Then the Quotes table should be visible
    And at least one quote row should be displayed

  @Positive @TC-Q-02
  # TC-Q-02: Yeni sitatın uğurla yaradılması
  Scenario: Create a new quote successfully
    When the admin opens the Add Quote form
    And enters quote text "Consistency builds lasting mastery." and author "QA Automation Author"
    And submits the quote form
    Then a success notification should appear
    And the quote with text "Consistency builds lasting mastery." should be listed in the Quotes table

  @Negative @TC-Q-03
  # TC-Q-03: Sitat mətni boş olduqda yaradılmanın qarşısının alınması
  Scenario: Prevent creating a quote with empty text field
    When the admin opens the Add Quote form
    And enters quote text "" and author "QA Automation Author"
    And submits the quote form
    Then a validation error message should be displayed
    And the quote should not be added to the table

  @Negative @TC-Q-04
  # TC-Q-04: Müəllif sahəsi boş olduqda yaradılmanın qarşısının alınması
  Scenario: Prevent creating a quote with empty author field
    When the admin opens the Add Quote form
    And enters quote text "Discipline outperforms motivation." and author ""
    And submits the quote form
    Then a validation error message should be displayed

  @Positive @TC-Q-05
  # TC-Q-05: Mövcud sitatın mətnini və müəllifini redaktə etmək
  Scenario: Edit an existing quote text and author
    Given a quote with text "Consistency builds lasting mastery." exists in the Quotes table
    When the admin edits the quote text to "Small daily steps create big results." and author to "Parabola Mentor"
    And saves the changes
    Then a success notification should appear
    And the updated quote text "Small daily steps create big results." should appear in the table

  @Positive @TC-Q-06
  # TC-Q-06: Mövcud sitatı silmək və təsdiqləmək
  Scenario: Delete an existing quote
    Given a quote with text "Small daily steps create big results." exists in the Quotes table
    When the admin deletes the quote and confirms deletion
    Then a success notification should appear
    And the quote with text "Small daily steps create big results." should no longer be in the table

  @Positive @TC-Q-07
  # TC-Q-07: Sitatları açar sözə görə axtarış/filtr etmək
  Scenario: Search or filter quotes by keyword
    When the admin searches for "Success" in the Quotes search input
    Then displayed quotes should match the search keyword "Success"

  @Positive @TC-Q-08
  # TC-Q-08: Sitatın aktiv/passiv statusunu dəyişmək
  Scenario: Toggle quote active or inactive status
    Given a quote exists in the Quotes table
    When the admin toggles the status of the quote
    Then the quote status indicator should update

  @Boundary @TC-Q-09
  # TC-Q-09: Sitat mətninin uzunluq sərhədlərinin (qısa, uzun, boş) yoxlanılması
  Scenario Outline: Validate quote text length boundaries
    When the admin opens the Add Quote form
    And enters quote text "<quoteText>" and author "<author>"
    And submits the quote form
    Then the quote creation result should be "<expectedResult>"

    Examples:
      | quoteText                                                                                                  | author       | expectedResult |
      | Ok.                                                                                                        | Author One   | success        |
      | A very long quote sentence prepared to test upper character boundary behavior in the Parabola quotes module. | Author Two   | success        |
      |                                                                                                            | Author Three | error          |

  @UI @Layout @TC-Q-10
  # TC-Q-10: Sitat əlavə etmə düyməsinin və cədvəl sütunlarının görünüşünün yoxlanılması
  Scenario: Verify Quotes form buttons and table columns alignment
    Then the Add Quote button should be enabled and visible
    And the Quotes table headers for quote text, author, and actions should be displayed