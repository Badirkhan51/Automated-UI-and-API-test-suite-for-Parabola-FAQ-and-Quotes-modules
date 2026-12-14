@API @Quotes @FAQ
# Quotes və FAQ endpoint-ləri üzrə REST API testləri
Feature: Parabola Quotes and FAQ REST API Automation
  As an API consumer or QA engineer
  I want to verify backend endpoints for Quotes and FAQ
  So that data integrity, status codes, and response payloads are reliable

  @Smoke @Positive @TC-API-01
  # TC-API-01: API vasitəsilə sitatların siyahısını almaq (GET)
  Scenario: Get list of quotes via API
    When a GET request is sent to the quotes endpoint
    Then the API response status code should be 200
    And the API response body should not be empty

  @Positive @TC-API-02
  # TC-API-02: POST sorğusu ilə yeni sitat yaratmaq və ID-ni yadda saxlamaq
  Scenario: Create a new quote via POST API request
    Given a valid quote payload with text "Focus on fundamentals first." and author "Vafa Isgandar"
    When a POST request is sent to the quotes endpoint
    Then the API response status code should be 200 or 201
    And the created quote ID should be stored for cleanup

  @Negative @TC-API-03
  # TC-API-03: Məcburi sahə (text) çatışmadıqda POST sorğusunun rədd edilməsi
  Scenario: Reject invalid quote payload with missing required fields
    Given an invalid quote payload with missing text
    When a POST request is sent to the quotes endpoint
    Then the API response status code should be 400 or 422

  @Positive @TC-API-04
  # TC-API-04: Mövcud sitatı API vasitəsilə yeniləmək (PUT/PATCH)
  Scenario: Update an existing quote via API
    Given an existing quote is created via API
    When a PUT or PATCH request updates the quote text to "Updated API quote text."
    Then the API response status code should be 200 or 204

  @Positive @TC-API-05
  # TC-API-05: Sitatı ID üzrə silmək (DELETE)
  Scenario: Delete a quote via DELETE API request
    Given an existing quote is created via API
    When a DELETE request is sent for that quote ID
    Then the API response status code should be 200 or 204

  @Negative @TC-API-06
  # TC-API-06: Mövcud olmayan sitat ID-si sorğulandığı halın yoxlanılması
  Scenario: Handle request for non-existent quote ID
    When a GET request is sent for quote ID "999999"
    Then the API response status code should be 404 or 400

  @Smoke @Positive @TC-API-07
  # TC-API-07: API vasitəsilə FAQ siyahısını almaq (GET)
  Scenario: Get list of FAQ items via API
    When a GET request is sent to the FAQ endpoint
    Then the API response status code should be 200
    And the API response body should not be empty

  @Positive @TC-API-08
  # TC-API-08: POST sorğusu ilə yeni FAQ elementi yaratmaq
  Scenario: Create a new FAQ item via POST API request
    Given a valid FAQ payload with question "How do I reset my password?" and answer "Use the password recovery option on login."
    When a POST request is sent to the FAQ endpoint
    Then the API response status code should be 200 or 201
    And the created FAQ ID should be stored for cleanup

  @Negative @TC-API-09
  # TC-API-09: Cavab sahəsi boş olduqda FAQ sorğusunun rədd edilməsi
  Scenario: Reject invalid FAQ payload with missing answer
    Given an invalid FAQ payload with missing answer
    When a POST request is sent to the FAQ endpoint
    Then the API response status code should be 400 or 422

  @Positive @TC-API-10
  # TC-API-10: FAQ elementini silmək (DELETE)
  Scenario: Delete an FAQ item via DELETE API request
    Given an existing FAQ item is created via API
    When a DELETE request is sent for that FAQ ID
    Then the API response status code should be 200 or 204

  @Negative @TC-API-11
  # TC-API-11: Token olmadıqda icazəsiz girişin (401/403) rədd edilməsi
  Scenario: Verify unauthorized access is rejected when token is missing
    Given no authentication token is provided
    When a POST request is sent to the quotes endpoint
    Then the API response status code should be 401 or 403

  @Boundary @TC-API-12
  # TC-API-12: Müxtəlif payload kombinasiyaları üzrə API status kodlarının yoxlanılması
  Scenario Outline: Validate API response status for various payloads
    Given a quote payload with text "<text>" and author "<author>"
    When a POST request is sent to the quotes endpoint
    Then the API response status code should be "<expectedStatus>"

    Examples:
      | text               | author      | expectedStatus |
      | Valid API quote    | QA Tester   | 200,201        |
      |                    | QA Tester   | 400,422        |
      | Valid text only    |             | 400,422        |