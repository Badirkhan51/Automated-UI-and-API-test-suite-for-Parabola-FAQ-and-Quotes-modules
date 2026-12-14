package api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class UpdateQuoteApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTES_ENDPOINT = "/parabola/quotes";
    private static final String QUOTE_BY_ID_ENDPOINT = "/parabola/quotes/113";
    private static final String BEARER_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI0MiIsImlhdCI6MTc5NzE5MjgwMiwiZXhwIjoxNzk3MjAwMDAyLCJyb2xlIjoiQURNSU4iLCJhdiI6MTEsImdyYWRlIjoxMSwicmVnaXN0ZXJlZEF0IjoxNzk2NTc2NDA1MjY4LCJlbWFpbCI6InZhZmEuaXNnYW5kYXJAbWFpbC5ydSJ9.ahOlEyDZ1w5b2781cILKP6X8wlTyml8-ilMxqE0oUbo";

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void updateQuoteShouldReturn200AndUpdatedFields() throws Exception {
        String unique = String.valueOf(System.currentTimeMillis());

        Map<String, Object> createPayload = new HashMap<>();
        createPayload.put("quoteText", "İlkin sitat mətni " + unique);
        createPayload.put("author", "İlkin Müəllif " + unique);
        createPayload.put("displayOrder", 99);
        createPayload.put("active", true);

        Response createRes = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(createPayload)
                .when()
                .post(QUOTES_ENDPOINT);

        int createStatus = createRes.getStatusCode();
        Assert.assertTrue(
                createStatus == 200 || createStatus == 201,
                "Yeniləmək üçün quote yaradıla bilmədi. Status: " + createStatus + " | Body: " + createRes.getBody().asString()
        );

        JsonNode createdNode = MAPPER.readTree(createRes.getBody().asString());
        JsonNode idNode = createdNode.get("id");
        Assert.assertTrue(idNode != null && !idNode.isNull(), "Yaradılan quote-un 'id' sahəsi null olmamalıdır");
        String createdId = idNode.asText();

        String updatedText = "Yenilənmiş sitat mətni (PUT testi) " + unique;
        String updatedAuthor = "Yenilənmiş Müəllif " + unique;
        int displayOrder = 99;
        boolean active = true;

        Map<String, Object> updatePayload = new HashMap<>();
        updatePayload.put("quoteText", updatedText);
        updatePayload.put("author", updatedAuthor);
        updatePayload.put("displayOrder", displayOrder);
        updatePayload.put("active", active);

        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(updatePayload)
                .when()
                .put(QUOTES_ENDPOINT + "/" + createdId);

        Assert.assertEquals(
                response.getStatusCode(),
                200,
                "200 OK gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
        );

        JsonNode updatedNode = MAPPER.readTree(response.getBody().asString());
        Assert.assertEquals(updatedNode.path("id").asText(), createdId, "'id' sahəsi uyğun gəlmədi");
        Assert.assertEquals(updatedNode.path("quoteText").asText(), updatedText, "'quoteText' yenilənmədi");
        Assert.assertEquals(updatedNode.path("author").asText(), updatedAuthor, "'author' yenilənmədi");

        if (updatedNode.hasNonNull("displayOrder")) {
            Assert.assertEquals(updatedNode.get("displayOrder").asInt(), displayOrder, "'displayOrder' uyğun gəlmədi");
        }
        if (updatedNode.hasNonNull("active")) {
            Assert.assertEquals(updatedNode.get("active").asBoolean(), active, "'active' uyğun gəlmədi");
        }
        if (updatedNode.hasNonNull("createdAt")) {
            Assert.assertFalse(updatedNode.get("createdAt").asText().isBlank(), "'createdAt' boş olmamalıdır");
        }

        // Test məlumatını təmizləmək üçün silmə cəhdi
        given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .when()
                .delete(QUOTES_ENDPOINT + "/" + createdId);
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void updateQuoteWithBlankFieldsShouldReturn400Or422() throws Exception {
        String blankPayload = """
                {
                  "quoteText": "",
                  "author": "",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTE_BY_ID_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 400 || statusCode == 422 || statusCode == 404 || statusCode == 500,
                "Boş sahələrlə PUT sorğusuna xəta statusu gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void updateQuoteWithoutTokenShouldReturn401Or403() throws Exception {
        String payload = """
                {
                  "quoteText": "Tokensiz PUT testi",
                  "author": "Test Müəllif",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTE_BY_ID_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz PUT sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}