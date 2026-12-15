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

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String QUOTES_ENDPOINT = System.getProperty(
            "parabola.quotes.endpoint",
            System.getenv().getOrDefault("PARABOLA_QUOTES_ENDPOINT", "/parabola/quotes")
    );
    private static final String SAMPLE_QUOTE_ID = System.getProperty("parabola.sample.quote.id", "999999");

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String resolveToken() {
        String token = System.getProperty("parabola.token", System.getenv("PARABOLA_TOKEN"));
        Assert.assertNotNull(
                token,
                "Auth token tapılmadı. '-Dparabola.token=...' və ya 'PARABOLA_TOKEN' ötürün."
        );
        Assert.assertFalse(token.isBlank(), "Auth token boş ola bilməz.");
        return token.trim();
    }

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void updateQuoteShouldReturn200AndUpdatedFields() throws Exception {
        String token = resolveToken();
        String unique = String.valueOf(System.currentTimeMillis());

        Map<String, Object> createPayload = new HashMap<>();
        createPayload.put("quoteText", "İlkin sitat mətni " + unique);
        createPayload.put("author", "İlkin Müəllif " + unique);
        createPayload.put("displayOrder", 99);
        createPayload.put("active", true);

        Response createRes = given()
                .header("Authorization", "Bearer " + token)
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

        try {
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
                    .header("Authorization", "Bearer " + token)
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
        } finally {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete(QUOTES_ENDPOINT + "/" + createdId);
        }
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void updateQuoteWithBlankFieldsShouldReturn400Or422() throws Exception {
        String token = resolveToken();
        String blankPayload = """
                {
                  "quoteText": "",
                  "author": "",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + SAMPLE_QUOTE_ID))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 400 || statusCode == 422,
                "Boş sahələrlə PUT sorğusuna 400 və ya 422 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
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

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + SAMPLE_QUOTE_ID))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz PUT sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}