package api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CreateFaqApiTest {

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String FAQ_ENDPOINT = "/parabola/faq";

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
    }

    @Test(groups = {"api", "faq", "positive"})
    public void createFaqShouldReturn200Or201AndCreatedFields() {
        String token = resolveToken();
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
                .header("Authorization", "Bearer " + token)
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

        // Test məlumatını təmizləmək üçün silmə
        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete(FAQ_ENDPOINT + "/" + idObj);
    }

    @Test(groups = {"api", "faq", "negative"})
    public void createFaqWithBlankFieldsShouldReturn400Or422() {
        String token = resolveToken();
        String blankPayload = """
                {
                  "question": "",
                  "answer": "",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        Response response = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(blankPayload)
                .when()
                .post(FAQ_ENDPOINT);

        int statusCode = response.getStatusCode();
        Assert.assertTrue(
                statusCode == 400 || statusCode == 422,
                "Boş sahələrlə sorğuya 400 və ya 422 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.getBody().asString()
        );
    }

    @Test(groups = {"api", "faq", "negative"})
    public void createFaqWithoutTokenShouldReturn401Or403() {
        String validPayload = """
                {
                  "question": "Tokensiz FAQ testi?",
                  "answer": "Tokensiz cavab mətni.",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        Response response = given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(validPayload)
                .when()
                .post(FAQ_ENDPOINT);

        int statusCode = response.getStatusCode();
        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz POST FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}