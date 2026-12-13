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
    private static final String QUOTES_PATH = "/api/quotes";
    private static final String FAQ_PATH = "/api/faqs";

    private String authToken;

    public ParabolaApiClient() {
        RestAssured.baseURI = BASE_URL;
    }

    public void setAuthToken(String authToken) {
        this.authToken = authToken;
    }

    public void clearAuthToken() {
        this.authToken = null;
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

    public Response getQuotes() {
        return baseRequest().when().get(QUOTES_PATH);
    }

    public Response getQuoteById(String id) {
        return baseRequest().when().get(QUOTES_PATH + "/" + id);
    }

    public Response createQuote(String text, String author) {
        Map<String, Object> body = new HashMap<>();
        if (text != null) {
            body.put("quote", text);
            body.put("text", text);
        }
        if (author != null) {
            body.put("author", author);
        }
        return baseRequest().body(body).when().post(QUOTES_PATH);
    }

    public Response updateQuote(String id, String text, String author) {
        Map<String, Object> body = new HashMap<>();
        if (text != null) {
            body.put("quote", text);
            body.put("text", text);
        }
        if (author != null) {
            body.put("author", author);
        }
        return baseRequest().body(body).when().put(QUOTES_PATH + "/" + id);
    }

    public Response deleteQuote(String id) {
        return baseRequest().when().delete(QUOTES_PATH + "/" + id);
    }

    public Response getFaqs() {
        return baseRequest().when().get(FAQ_PATH);
    }

    public Response createFaq(String question, String answer) {
        Map<String, Object> body = new HashMap<>();
        if (question != null) {
            body.put("question", question);
        }
        if (answer != null) {
            body.put("answer", answer);
        }
        return baseRequest().body(body).when().post(FAQ_PATH);
    }

    public Response deleteFaq(String id) {
        return baseRequest().when().delete(FAQ_PATH + "/" + id);
    }
}
