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

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String FAQ_BY_ID_ENDPOINT = "/parabola/faq/105";
    private static final String BEARER_TOKEN = "61bd6934237aae3e61358902f72ee2510e9983beb8a4b511e239377840a18980";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    public void updateFaqShouldReturn200AndUpdatedFields() {
        String updatedQuestion = "Yenilənmiş sual mətni (PUT testi)?";
        String updatedAnswer = "Yenilənmiş cavab mətni (PUT testi).";
        int displayOrder = 99;
        boolean active = true;

        Map<String, Object> payload = new HashMap<>();
        payload.put("question", updatedQuestion);
        payload.put("answer", updatedAnswer);
        payload.put("displayOrder", displayOrder);
        payload.put("active", active);

        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(payload)
                .when()
                .put(FAQ_BY_ID_ENDPOINT);

        Assert.assertEquals(
                response.getStatusCode(),
                200,
                "200 OK gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
        );

        Assert.assertEquals(response.jsonPath().getInt("id"), 105, "'id' sahəsi 105 olmalıdır");
        Assert.assertEquals(response.jsonPath().getString("question"), updatedQuestion, "'question' yenilənmədi");
        Assert.assertEquals(response.jsonPath().getString("answer"), updatedAnswer, "'answer' yenilənmədi");
        Assert.assertEquals(response.jsonPath().getInt("displayOrder"), displayOrder, "'displayOrder' uyğun gəlmədi");
        Assert.assertEquals(response.jsonPath().getBoolean("active"), active, "'active' uyğun gəlmədi");
        Assert.assertNotNull(response.jsonPath().get("createdAt"), "'createdAt' sahəsi null olmamalıdır");
    }

    @Test
    public void updateFaqWithBlankFieldsShouldReturn400Or422() throws Exception {
        String blankPayload = """
                {
                  "question": "",
                  "answer": "",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_BY_ID_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 400 || statusCode == 422,
                "Boş sahələrlə PUT FAQ sorğusuna 400 və ya 422 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test
    public void updateFaqWithoutTokenShouldReturn401Or403() throws Exception {
        String payload = """
                {
                  "question": "Tokensiz sual yeniləmə?",
                  "answer": "Tokensiz cavab mətni.",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_BY_ID_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz PUT FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}