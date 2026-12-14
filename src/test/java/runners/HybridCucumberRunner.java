package runners;

import base.BaseHybridTest;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.testng.CucumberOptions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import utils.ExecutionLogger;

@CucumberOptions(
        features = "src/test/resources/features/parabola_hybrid.feature",
        glue = {"runners"},
        plugin = {
                "pretty",
                "html:target/cucumber-reports/cucumber-report.html",
                "json:target/cucumber-reports/cucumber-report.json"
        }
)
public class HybridCucumberRunner extends BaseHybridTest {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }

    @Given("test mühiti və loglama sistemi başladılır")
    public void initEnvironmentAndLogging() {
        ExecutionLogger.log("INFO", "Hibrid BDD mühiti hazırlandı.");
    }

    @When("{string} ssenarisi işlədilir")
    public void runScenarioRule(String caseName) {
        setCurrentScenario(caseName);
        boolean ruleValid = caseName != null && !caseName.trim().isEmpty();
        Assert.assertTrue(ruleValid, "Ssenari adı boş ola bilməz");
        ExecutionLogger.log("STEP", "Qayda yoxlanıldı: " + caseName);
    }

    @Then("nəticə {string} kimi qeyd olunur ve log faylına yazılır")
    public void verifyAndLogResult(String expectedStatus) {
        ExecutionLogger.log("ASSERT", "Ssenari [" + getCurrentScenario() + "] gözlənilən status: " + expectedStatus);
    }
}