package stepdefs;

import api.ParabolaApiClient;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// Quotes və FAQ REST API ssenarilərinin Java qarşılığı
public class ApiSteps {

    private static final String SAMPLE_QUOTE_ID = System.getProperty("parabola.sample.quote.id", "999999");
    private static final String SAMPLE_FAQ_ID = System.getProperty("parabola.sample.faq.id", "999999");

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
        Assert.assertNotNull(lastResponse, "API cavabı null olmamalıdır");
        Assert.assertEquals(
                lastResponse.getStatusCode(),
                expectedCode,
                "Gözlənilən status kodu uyğun gəlmədi. Body: " + lastResponse.getBody().asString()
        );
    }

    @And("the API response body should not be empty")
    public void apiResponseBodyNotEmpty() {
        Assert.assertNotNull(lastResponse, "API cavabı null olmamalıdır");
        String body = lastResponse.getBody().asString();
        Assert.assertNotNull(body, "API cavab gövdəsi null olmamalıdır");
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
        if (idObj != null && !String.valueOf(idObj).isBlank()) {
            storedQuoteId = String.valueOf(idObj).trim();
        }
    }

    @Then("the API response status code should be {int} or {int}")
    public void apiStatusCodeShouldBeOneOf(int code1, int code2) {
        Assert.assertNotNull(lastResponse, "API cavabı null olmamalıdır");
        int actual = lastResponse.getStatusCode();
        Assert.assertTrue(
                actual == code1 || actual == code2,
                "Gözlənilən kodlar " + code1 + " və ya " + code2 + " idi, amma gəldi: " + actual
                        + " | Body: " + lastResponse.getBody().asString()
        );
    }

    @And("the created quote ID should be stored for cleanup")
    public void createdQuoteIdStored() {
        Assert.assertNotNull(lastResponse, "API cavabı mövcud olmalıdır");
        Assert.assertNotNull(storedQuoteId, "Yaradılan quote ID yadda saxlanılmadı. Body: " + lastResponse.getBody().asString());
    }

    @Given("an invalid quote payload with missing text")
    public void invalidQuotePayloadMissingText() {
        this.currentQuoteText = "";
        this.currentQuoteAuthor = "Vafa Isgandar";
    }

    @Given("an existing quote is created via API")
    public void existingQuoteCreatedViaApi() {
        Response res = apiClient.createQuote("Temporary quote", "Tester");
        int status = res.getStatusCode();
        Assert.assertTrue(
                status == 200 || status == 201,
                "Müvəqqəti quote yaradıla bilmədi. Status: " + status + " | Body: " + res.getBody().asString()
        );
        Object idObj = res.jsonPath().get("id");
        Assert.assertNotNull(idObj, "Yaradılan quote-un ID-si null olmamalıdır");
        storedQuoteId = String.valueOf(idObj).trim();
    }

    @When("a PUT or PATCH request updates the quote text to {string}")
    public void updateQuoteText(String newText) {
        String idToUse = storedQuoteId != null ? storedQuoteId : SAMPLE_QUOTE_ID;
        lastResponse = apiClient.updateQuote(idToUse, newText, currentQuoteAuthor);
    }

    @When("a DELETE request is sent for that quote ID")
    public void deleteQuoteByStoredId() {
        Assert.assertNotNull(storedQuoteId, "Silmək üçün quote ID tapılmadı");
        lastResponse = apiClient.deleteQuote(storedQuoteId);
    }

    @When("a DELETE request is sent for non-existent quote ID")
    public void deleteNonExistentQuoteId() {
        lastResponse = apiClient.deleteQuote(SAMPLE_QUOTE_ID);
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
        if (idObj != null && !String.valueOf(idObj).isBlank()) {
            storedFaqId = String.valueOf(idObj).trim();
        }
    }

    @And("the created FAQ ID should be stored for cleanup")
    public void createdFaqIdStored() {
        Assert.assertNotNull(lastResponse, "API cavabı mövcud olmalıdır");
        Assert.assertNotNull(storedFaqId, "Yaradılan FAQ ID yadda saxlanılmadı. Body: " + lastResponse.getBody().asString());
    }

    @Given("an invalid FAQ payload with missing answer")
    public void invalidFaqPayloadMissingAnswer() {
        this.currentFaqQuestion = "Valid question?";
        this.currentFaqAnswer = "";
    }

    @Given("an existing FAQ item is created via API")
    public void existingFaqCreatedViaApi() {
        Response res = apiClient.createFaq("Temp question?", "Temp answer.");
        int status = res.getStatusCode();
        Assert.assertTrue(
                status == 200 || status == 201,
                "Müvəqqəti FAQ yaradıla bilmədi. Status: " + status + " | Body: " + res.getBody().asString()
        );
        Object idObj = res.jsonPath().get("id");
        Assert.assertNotNull(idObj, "Yaradılan FAQ-ın ID-si null olmamalıdır");
        storedFaqId = String.valueOf(idObj).trim();
    }

    @When("a DELETE request is sent for that FAQ ID")
    public void deleteFaqByStoredId() {
        Assert.assertNotNull(storedFaqId, "Silmək üçün FAQ ID tapılmadı");
        lastResponse = apiClient.deleteFaq(storedFaqId);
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
        Assert.assertNotNull(lastResponse, "API cavabı null olmamalıdır");
        List<String> expectedList = Arrays.stream(expectedCodesCsv.split(","))
                .map(String::trim)
                .collect(Collectors.toList());
        String actualCode = String.valueOf(lastResponse.getStatusCode());
        Assert.assertTrue(
                expectedList.contains(actualCode),
                "Gözlənilən status kodları [" + expectedCodesCsv + "] idi, amma gəldi: " + actualCode
                        + " | Body: " + lastResponse.getBody().asString()
        );
    }
}