package stepdefs;

import api.ParabolaApiClient;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.Arrays;
import java.util.List;

// Quotes və FAQ REST API ssenarilərinin Java qarşılığı
public class ApiSteps {

    private final ParabolaApiClient apiClient = new ParabolaApiClient();
    private Response lastResponse;
    private String storedQuoteId;
    private String storedFaqId;
    private String currentQuoteText = "Default quote";
    private String currentQuoteAuthor = "Default author";
    private String currentFaqQuestion = "Default question?";
    private String currentFaqAnswer = "Default answer.";

    @When("a GET request is sent to the quotes endpoint")
    public void getQuotesRequest() {
        lastResponse = apiClient.getQuotes();
    }

    @Then("the API response status code should be {int}")
    public void apiStatusCodeShouldBe(int expectedCode) {
        Assert.assertEquals(lastResponse.getStatusCode(), expectedCode, "Gözlənilən status kodu uyğun gəlmədi");
    }

    @And("the API response body should not be empty")
    public void apiResponseBodyNotEmpty() {
        String body = lastResponse.getBody().asString();
        Assert.assertNotNull(body);
        Assert.assertFalse(body.isBlank(), "API cavab gövdəsi boş olmamalıdır");
    }

    @Given("a valid quote payload with text {string} and author {string}")
    public void validQuotePayload(String text, String author) {
        this.currentQuoteText = text;
        this.currentQuoteAuthor = author;
    }

    @When("a POST request is sent to the quotes endpoint")
    public void postQuotesRequest() {
        lastResponse = apiClient.createQuote(currentQuoteText, currentQuoteAuthor);
        Object idObj = lastResponse.jsonPath().get("id");
        if (idObj != null) {
            storedQuoteId = String.valueOf(idObj);
        }
    }

    @Then("the API response status code should be {int} or {int}")
    public void apiStatusCodeShouldBeOneOf(int code1, int code2) {
        int actual = lastResponse.getStatusCode();
        Assert.assertTrue(actual == code1 || actual == code2,
                "Gözlənilən kodlar " + code1 + " və ya " + code2 + " idi, amma gəldi: " + actual);
    }

    @And("the created quote ID should be stored for cleanup")
    public void createdQuoteIdStored() {
        Assert.assertNotNull(lastResponse, "API cavabı mövcud olmalıdır");
    }

    @Given("an invalid quote payload with missing text")
    public void invalidQuotePayloadMissingText() {
        this.currentQuoteText = "";
        this.currentQuoteAuthor = "Vafa Isgandar";
    }

    @Given("an existing quote is created via API")
    public void existingQuoteCreatedViaApi() {
        Response res = apiClient.createQuote("Temporary quote", "Tester");
        Object idObj = res.jsonPath().get("id");
        if (idObj != null) {
            storedQuoteId = String.valueOf(idObj);
        }
    }

    @When("a PUT or PATCH request updates the quote text to {string}")
    public void updateQuoteText(String newText) {
        String idToUse = storedQuoteId != null ? storedQuoteId : "1";
        lastResponse = apiClient.updateQuote(idToUse, newText, currentQuoteAuthor);
    }

    @When("a DELETE request is sent for that quote ID")
    public void deleteQuoteByStoredId() {
        String idToUse = storedQuoteId != null ? storedQuoteId : "1";
        lastResponse = apiClient.deleteQuote(idToUse);
    }

    @When("a GET request is sent for quote ID {string}")
    public void getQuoteById(String id) {
        lastResponse = apiClient.getQuoteById(id);
    }

    @When("a GET request is sent to the FAQ endpoint")
    public void getFaqRequest() {
        lastResponse = apiClient.getFaqs();
    }

    @Given("a valid FAQ payload with question {string} and answer {string}")
    public void validFaqPayload(String question, String answer) {
        this.currentFaqQuestion = question;
        this.currentFaqAnswer = answer;
    }

    @When("a POST request is sent to the FAQ endpoint")
    public void postFaqRequest() {
        lastResponse = apiClient.createFaq(currentFaqQuestion, currentFaqAnswer);
        Object idObj = lastResponse.jsonPath().get("id");
        if (idObj != null) {
            storedFaqId = String.valueOf(idObj);
        }
    }

    @And("the created FAQ ID should be stored for cleanup")
    public void createdFaqIdStored() {
        Assert.assertNotNull(lastResponse, "API cavabı mövcud olmalıdır");
    }

    @Given("an invalid FAQ payload with missing answer")
    public void invalidFaqPayloadMissingAnswer() {
        this.currentFaqQuestion = "Valid question?";
        this.currentFaqAnswer = "";
    }

    @Given("an existing FAQ item is created via API")
    public void existingFaqCreatedViaApi() {
        Response res = apiClient.createFaq("Temp question?", "Temp answer.");
        Object idObj = res.jsonPath().get("id");
        if (idObj != null) {
            storedFaqId = String.valueOf(idObj);
        }
    }

    @When("a DELETE request is sent for that FAQ ID")
    public void deleteFaqByStoredId() {
        String idToUse = storedFaqId != null ? storedFaqId : "1";
        lastResponse = apiClient.deleteFaq(idToUse);
    }

    @Given("no authentication token is provided")
    public void noAuthTokenProvided() {
        apiClient.clearAuthToken();
    }

    @Given("a quote payload with text {string} and author {string}")
    public void quotePayloadWithTextAndAuthor(String text, String author) {
        this.currentQuoteText = text;
        this.currentQuoteAuthor = author;
    }

    @Then("the API response status code should be {string}")
    public void apiStatusCodeShouldMatchList(String expectedCodesCsv) {
        List<String> expectedList = Arrays.asList(expectedCodesCsv.split(","));
        String actualCode = String.valueOf(lastResponse.getStatusCode());
        Assert.assertTrue(expectedList.contains(actualCode.trim()),
                "Gözlənilən status kodları [" + expectedCodesCsv + "] idi, amma gəldi: " + actualCode);
    }
}