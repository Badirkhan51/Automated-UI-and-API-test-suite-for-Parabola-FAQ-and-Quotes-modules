package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.HashMap;
import java.util.Map;

// Quotes və FAQ REST API sorğularını göndərən sinif
public class ParabolaApiClient {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTES_PATH = "/parabola/quotes";
    private static final String FAQS_LIST_PATH = "/parabola/faqs";
    private static final String FAQ_ITEM_PATH = "/parabola/faq";

    private String authToken;

    public ParabolaApiClient() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    public ParabolaApiClient(String authToken) {
        this();
        this.authToken = authToken;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public void clearAuthToken() {
        this.authToken = null;
    }

    public String getAuthToken() {
        return this.authToken;
    }

    private RequestSpecification baseRequest() {
        RequestSpecification spec = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);

        if (authToken != null && !authToken.isBlank()) {
            spec.header("Authorization", "Bearer " + authToken);
        }
        return spec;
    }

    // --- QUOTES ---

    public Response getQuotes() {
        return baseRequest().when().get(QUOTES_PATH);
    }

    public Response getQuoteById(Object id) {
        return baseRequest().when().get(QUOTES_PATH + "/" + id);
    }

    public Response createQuote(String text, String author) {
        Map<String, Object> body = new HashMap<>();
        if (text != null) {
            body.put("quote", text);
        }
        if (author != null) {
            body.put("author", author);
        }
        return baseRequest().body(body).when().post(QUOTES_PATH);
    }

    public Response createQuoteWithPayload(Map<String, Object> payload) {
        return baseRequest().body(payload).when().post(QUOTES_PATH);
    }

    public Response updateQuote(Object id, String text, String author) {
        Map<String, Object> body = new HashMap<>();
        if (text != null) {
            body.put("quote", text);
        }
        if (author != null) {
            body.put("author", author);
        }
        return baseRequest().body(body).when().put(QUOTES_PATH + "/" + id);
    }

    public Response deleteQuote(Object id) {
        return baseRequest().when().delete(QUOTES_PATH + "/" + id);
    }

    // --- FAQ ---

    public Response getFaqsFromListEndpoint() {
        return baseRequest().when().get(FAQS_LIST_PATH);
    }

    public Response getFaqs() {
        return baseRequest().when().get(FAQ_ITEM_PATH);
    }

    public Response getFaqById(Object id) {
        return baseRequest().when().get(FAQ_ITEM_PATH + "/" + id);
    }

    public Response createFaq(String question, String answer) {
        return createFaq(question, answer, 99, true);
    }

    public Response createFaq(String question, String answer, Integer displayOrder, Boolean active) {
        Map<String, Object> body = new HashMap<>();
        if (question != null) {
            body.put("question", question);
        }
        if (answer != null) {
            body.put("answer", answer);
        }
        if (displayOrder != null) {
            body.put("displayOrder", displayOrder);
        }
        if (active != null) {
            body.put("active", active);
        }
        return baseRequest().body(body).when().post(FAQ_ITEM_PATH);
    }

    public Response createFaqWithPayload(Map<String, Object> payload) {
        return baseRequest().body(payload).when().post(FAQ_ITEM_PATH);
    }

    public Response updateFaq(Object id, String question, String answer, Integer displayOrder, Boolean active) {
        Map<String, Object> body = new HashMap<>();
        if (question != null) {
            body.put("question", question);
        }
        if (answer != null) {
            body.put("answer", answer);
        }
        if (displayOrder != null) {
            body.put("displayOrder", displayOrder);
        }
        if (active != null) {
            body.put("active", active);
        }
        return baseRequest().body(body).when().put(FAQ_ITEM_PATH + "/" + id);
    }

    public Response deleteFaq(Object id) {
        return baseRequest().when().delete(FAQ_ITEM_PATH + "/" + id);
    }
}