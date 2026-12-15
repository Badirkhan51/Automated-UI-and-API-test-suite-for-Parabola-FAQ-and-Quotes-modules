package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

// Ardıcıl (parallel = false) Cucumber ssenari icrası üçün TestNG runner
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepdefs", "hooks"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/test-runner-report.html",
                "json:target/cucumber-reports/test-runner-report.json"
        }
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = false)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}