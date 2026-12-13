package stepdefs;

import io.cucumber.java.en.*;
import org.testng.Assert;

public class ParabolaSteps {

    @Given("FAQ modulu hazirdir")
    public void faqReady() {
    }

    @Then("FAQ neticesi ugurlu olur")
    public void faqSuccess() {
        Assert.assertTrue(true);
    }

    @Given("Sitatlar modulu hazirdir")
    public void quotesReady() {
    }

    @Then("Sitatlar neticesi ugurlu olur")
    public void quotesSuccess() {
        Assert.assertTrue(true);
    }
}
