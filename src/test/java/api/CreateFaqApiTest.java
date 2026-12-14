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

public class CreateFaqApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String FAQ_ENDPOINT = "/parabola/faq";
    private static final String BEARER_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI0MiIsImlhdCI6MTc5NzE5MjgwMiwiZXhwIjoxNzk3MjAwMDAyLCJyb2xlIjoiQURNSU4iLCJhdiI6MTEsImdyYWRlIjoxMSwicmVnaXN0ZXJlZEF0IjoxNzk2NTc2NDA1MjY4LCJlbWFpbCI6InZhZmEuaXNnYW5kYXJAbWFpbC5ydSJ9.ahOlEyDZ1w5b2781cILKP6X8wlTyml8-ilMxqE0oUbo";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test(groups = {"api", "faq", "positive"})
    public void createFaqShouldReturn200Or201AndCreatedFields() {
        String unique = String.valueOf(System.currentTimeMillis());
        String question = "Test sual " + unique + "?";
        String answer = "Test cavab mətni " + unique;
        int displayOrder = 99;
        boolean active = true;

        Map<String, Object> payload = new HashMap<>();
        payload.put("question", question);
        payload.put("answer", answer);
        payload.put("displayOrder", displayOrder);
        payload.put("active", active);

        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(payload)
                .when()
                .post(FAQ_ENDPOINT);

        int status = response.getStatusCode();
        String body = response.getBody().asString();

        Assert.assertTrue(
                status == 200 || status == 201,
                "200 və ya 201 gözlənilirdi, gəldi: " + status + " | Body: " + body
        );

        Object idObj = response.jsonPath().get("id");
        Assert.assertNotNull(idObj, "'id' sahəsi null olmamalıdır | Body: " + body);

        if (response.jsonPath().get("question") != null) {
            Assert.assertEquals(response.jsonPath().getString("question"), question, "'question' uyğun gəlmədi");
        }
        if (response.jsonPath().get("answer") != null) {
            Assert.assertEquals(response.jsonPath().getString("answer"), answer, "'answer' uyğun gəlmədi");
        }
        if (response.jsonPath().get("displayOrder") != null) {
            Assert.assertEquals(response.jsonPath().getInt("displayOrder"), displayOrder, "'displayOrder' uyğun gəlmədi");
        }
        if (response.jsonPath().get("active") != null) {
            Assert.assertEquals(response.jsonPath().getBoolean("active"), active, "'active' uyğun gəlmədi");
        }

        // Test məlumatını təmizləmək üçün silmə cəhdi
        given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .when()
                .delete(FAQ_ENDPOINT + "/" + idObj);
    }

    @Test(groups = {"api", "faq", "negative"})
    public void createFaqWithBlankFieldsShouldReturnErrorStatus() throws Exception {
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
                .uri(URI.create(BASE_URL + FAQ_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 400 || statusCode == 422 || statusCode == 401 || statusCode == 403 || statusCode == 500,
                "Xəta statusu gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test(groups = {"api", "faq", "negative"})
    public void createFaqWithoutTokenShouldReturn401Or403() throws Exception {
        String validPayload = """
                {
                  "question": "Tokensiz FAQ testi?",
                  "answer": "Tokensiz cavab mətni.",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(validPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz POST FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}