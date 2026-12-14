package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import listeners.TestLogListener;
import org.testng.annotations.Listeners;

@Listeners(TestLogListener.class)
@CucumberOptions(
        features = "src/test/resources/features/ui_scenarios.feature",
        glue = {"ui"},
        tags = "@UiSmoke",
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json"
        }
)
public class CucumberTestRunner extends AbstractTestNGCucumberTests {
}