package stepdefs;

import api.ParabolaApiClient;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import org.testng.Assert;

public class ParabolaSteps {

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );

    private final ParabolaApiClient apiClient = new ParabolaApiClient();
    private Response moduleCheckResponse;

    @Given("FAQ modulu hazirdir")
    public void faqReady() {
        Assert.assertNotNull(BASE_URL, "BASE_URL təyin edilməlidir");
        Assert.assertFalse(BASE_URL.isBlank(), "BASE_URL boş ola bilməz");
        moduleCheckResponse = apiClient.getFaqs();
        Assert.assertNotNull(moduleCheckResponse, "FAQ modulu üçün API cavabı alınmadı");
        int code = moduleCheckResponse.getStatusCode();
        Assert.assertTrue(
                code == 200 || code == 401 || code == 403,
                "FAQ modulunun əlçatanlığı təsdiqlənmədi. Status: " + code
        );
    }

    @Then("FAQ neticesi ugurlu olur")
    public void faqSuccess() {
        Assert.assertNotNull(moduleCheckResponse, "FAQ modul yoxlaması icra edilməyib");
        int code = moduleCheckResponse.getStatusCode();
        Assert.assertTrue(
                code >= 200 && code < 300,
                "FAQ nəticəsi uğurlu olmadı. Status: " + code + " | Body: " + moduleCheckResponse.getBody().asString()
        );
    }

    @Given("Sitatlar modulu hazirdir")
    public void quotesReady() {
        Assert.assertNotNull(BASE_URL, "BASE_URL təyin edilməlidir");
        Assert.assertFalse(BASE_URL.isBlank(), "BASE_URL boş ola bilməz");
        moduleCheckResponse = apiClient.getQuotes();
        Assert.assertNotNull(moduleCheckResponse, "Sitatlar modulu üçün API cavabı alınmadı");
        int code = moduleCheckResponse.getStatusCode();
        Assert.assertTrue(
                code == 200 || code == 401 || code == 403,
                "Sitatlar modulunun əlçatanlığı təsdiqlənmədi. Status: " + code
        );
    }

    @Then("Sitatlar neticesi ugurlu olur")
    public void quotesSuccess() {
        Assert.assertNotNull(moduleCheckResponse, "Sitatlar modul yoxlaması icra edilməyib");
        int code = moduleCheckResponse.getStatusCode();
        Assert.assertTrue(
                code >= 200 && code < 300,
                "Sitatlar nəticəsi uğurlu olmadı. Status: " + code + " | Body: " + moduleCheckResponse.getBody().asString()
        );
    }
}