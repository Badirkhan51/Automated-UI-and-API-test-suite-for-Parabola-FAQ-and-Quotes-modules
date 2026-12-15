package api;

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

public class UpdateFaqApiTest {

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String FAQ_ENDPOINT = System.getProperty(
            "parabola.faq.endpoint",
            System.getenv().getOrDefault("PARABOLA_FAQ_ENDPOINT", "/parabola/faq")
    );
    private static final String SAMPLE_FAQ_ID = System.getProperty("parabola.sample.faq.id", "999999");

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

    @Test(groups = {"api", "faq", "positive"})
    public void updateFaqShouldReturn200AndUpdatedFields() {
        String token = resolveToken();
        String unique = String.valueOf(System.currentTimeMillis());

        Map<String, Object> createPayload = new HashMap<>();
        createPayload.put("question", "İlkin test sualı " + unique + "?");
        createPayload.put("answer", "İlkin test cavabı " + unique);
        createPayload.put("displayOrder", 99);
        createPayload.put("active", true);

        Response createRes = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(createPayload)
                .when()
                .post(FAQ_ENDPOINT);

        int createStatus = createRes.getStatusCode();
        Assert.assertTrue(
                createStatus == 200 || createStatus == 201,
                "Yeniləmək üçün FAQ yaradıla bilmədi. Status: " + createStatus + " | Body: " + createRes.getBody().asString()
        );

        Object createdId = createRes.jsonPath().get("id");
        Assert.assertNotNull(createdId, "Yaradılan FAQ-ın 'id' sahəsi null olmamalıdır");

        try {
            String updatedQuestion = "Yenilənmiş sual mətni (PUT testi) " + unique + "?";
            String updatedAnswer = "Yenilənmiş cavab mətni (PUT testi) " + unique;
            int displayOrder = 99;
            boolean active = true;

            Map<String, Object> updatePayload = new HashMap<>();
            updatePayload.put("question", updatedQuestion);
            updatePayload.put("answer", updatedAnswer);
            updatePayload.put("displayOrder", displayOrder);
            updatePayload.put("active", active);

            Response response = given()
                    .header("Authorization", "Bearer " + token)
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .body(updatePayload)
                    .when()
                    .put(FAQ_ENDPOINT + "/" + createdId);

            Assert.assertEquals(
                    response.getStatusCode(),
                    200,
                    "200 OK gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
            );

            Assert.assertEquals(
                    String.valueOf(response.jsonPath().get("id")),
                    String.valueOf(createdId),
                    "'id' sahəsi uyğun gəlmədi"
            );
            Assert.assertEquals(response.jsonPath().getString("question"), updatedQuestion, "'question' yenilənmədi");
            Assert.assertEquals(response.jsonPath().getString("answer"), updatedAnswer, "'answer' yenilənmədi");

            Object displayOrderObj = response.jsonPath().get("displayOrder");
            if (displayOrderObj != null) {
                Assert.assertEquals(
                        Integer.parseInt(String.valueOf(displayOrderObj)),
                        displayOrder,
                        "'displayOrder' uyğun gəlmədi"
                );
            }

            if (response.jsonPath().get("active") != null) {
                Assert.assertEquals(response.jsonPath().getBoolean("active"), active, "'active' uyğun gəlmədi");
            }
            if (response.jsonPath().get("createdAt") != null) {
                Assert.assertNotNull(response.jsonPath().get("createdAt"), "'createdAt' sahəsi null olmamalıdır");
            }
        } finally {
            given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete(FAQ_ENDPOINT + "/" + createdId);
        }
    }

    @Test(groups = {"api", "faq", "negative"})
    public void updateFaqWithBlankFieldsShouldReturn400Or422() throws Exception {
        String token = resolveToken();
        String blankPayload = """
                {
                  "question": "",
                  "answer": "",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_ENDPOINT + "/" + SAMPLE_FAQ_ID))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 400 || statusCode == 422,
                "Boş sahələrlə PUT FAQ sorğusuna 400 və ya 422 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test(groups = {"api", "faq", "negative"})
    public void updateFaqWithoutTokenShouldReturn401Or403() throws Exception {
        String payload = """
                {
                  "question": "Tokensiz sual yeniləmə?",
                  "answer": "Tokensiz cavab mətni.",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_ENDPOINT + "/" + SAMPLE_FAQ_ID))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz PUT FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}