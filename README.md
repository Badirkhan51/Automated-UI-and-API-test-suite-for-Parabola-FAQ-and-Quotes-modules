Markdown
# Parabola Test Automation Framework (`parabola-test-framework`)

Automated UI and BDD test automation framework for the **Parabola** test platform (`https://test.parabola.az`), built with **Java**, **Selenium WebDriver**, **TestNG**, **Cucumber (BDD)**, **Apache Maven**, and **Apache Log4j2**.

## Key Capabilities & Test Coverage

* **UI & Functional Test Suite (`AdditionalUiTests`):** Covers admin and public UI flows including Quotes (`quotes`), FAQ (`faq`), smoke (`smoke`), and regression (`regression`) test cases.
* **Authentication, Login & Session/Token Flows:** Includes test scenarios verifying login flows (email/password authentication and post-login navigation/session or token behavior) alongside unauthenticated guest access checks on public pages.
* **BDD / Cucumber Scenarios (`ui_scenarios.feature`, `UiSteps`, `CucumberTestRunner`):** Gherkin scenarios executed via TestNG runner with tag filtering (`@UiSmoke`) and Cucumber HTML/JSON reports.
* **Parallel Execution & Thread Safety (`DriverManager`):** Uses `ThreadLocal<WebDriver>` to keep browser sessions isolated during parallel TestNG execution.
* **Centralized Logging & Listeners (`log4j2.xml`, `TestLogListener`):** Logs test lifecycle events (`PASS`, `FAIL`, `SKIP` and suite summaries) to both the console and `target/logs/automation.log`.

## Project Structure

```text
parabola-test-framework/
├── pom.xml
├── testng.xml
├── Screenshots/
└── src/
    └── test/
        ├── java/
        │   ├── listeners/
        │   │   └── TestLogListener.java
        │   ├── runners/
        │   │   └── CucumberTestRunner.java
        │   ├── tests/
        │   │   └── AdditionalUiTests.java
        │   ├── ui/
        │   │   └── UiSteps.java
        │   └── utilities/
        │       └── DriverManager.java
        └── resources/
            ├── features/
            │   └── ui_scenarios.feature
            └── log4j2.xml
Configuration & Credentials Handling

Target Environment: https://test.parabola.az

Auth / Test Account Parameters: Login, email, password, and token/session checks are executed against test accounts in the test environment. Avoid committing sensitive production credentials or live tokens in plain text; configure test values via environment variables or test configuration where applicable (e.g., PARABOLA_TEST_EMAIL, PARABOLA_TEST_PASSWORD, PARABOLA_AUTH_TOKEN).

Running the Tests

1. Run Cucumber BDD Scenarios

Bash
mvn test -Dtest=CucumberTestRunner
2. Run TestNG Suite (testng.xml)

Bash
mvn test -Dsurefire.suiteXmlFiles=testng.xml
Execution Evidence, Logs & Reports

Screenshots: Execution captures and visual evidence are stored under the Screenshots/ directory in the repository.

Execution Log: target/logs/automation.log

Cucumber Reports: target/cucumber-reports/cucumber.html and target/cucumber-reports/cucumber.json

Notes

Some admin section tests depend on environment availability, authentication/redirect behavior, and test data state on https://test.parabola.az.

Parallel runs rely on DriverManager (ThreadLocal<WebDriver>) to prevent WebDriver cross-talk between threads.


---

İstəsən, `Screenshots/` qovluğundakı konkret şəkil fayllarının adlarını yazsan, həmin bölmədə fayl adlarını da dəqiq göstərə bilərəm.
