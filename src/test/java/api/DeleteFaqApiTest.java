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

public class DeleteFaqApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String FAQ_ENDPOINT = "/parabola/faq";
    private static final String FAQ_BY_ID_ENDPOINT = "/parabola/faq/105";
    private static final String BEARER_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI0MiIsImlhdCI6MTc5NzE5MjgwMiwiZXhwIjoxNzk3MjAwMDAyLCJyb2xlIjoiQURNSU4iLCJhdiI6MTEsImdyYWRlIjoxMSwicmVnaXN0ZXJlZEF0IjoxNzk2NTc2NDA1MjY4LCJlbWFpbCI6InZhZmEuaXNnYW5kYXJAbWFpbC5ydSJ9.ahOlEyDZ1w5b2781cILKP6X8wlTyml8-ilMxqE0oUbo";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test(groups = {"api", "faq", "positive"})
    public void createAndDeleteFaqShouldReturn200Or204() {
        String unique = String.valueOf(System.currentTimeMillis());

        Map<String, Object> payload = new HashMap<>();
        payload.put("question", "Silinəcək test sual " + unique + "?");
        payload.put("answer", "Silinəcək test cavab " + unique);
        payload.put("displayOrder", 99);
        payload.put("active", true);

        Response createRes = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .body(payload)
                .when()
                .post(FAQ_ENDPOINT);

        int createStatus = createRes.getStatusCode();
        Assert.assertTrue(
                createStatus == 200 || createStatus == 201,
                "Silmək üçün FAQ yaradıla bilmədi. Status: " + createStatus + " | Body: " + createRes.getBody().asString()
        );

        Object createdId = createRes.jsonPath().get("id");
        Assert.assertNotNull(createdId, "Yaradılan FAQ-ın 'id' sahəsi null olmamalıdır");

        Response deleteRes = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .accept(ContentType.JSON)
                .when()
                .delete(FAQ_ENDPOINT + "/" + createdId);

        int deleteStatus = deleteRes.getStatusCode();
        Assert.assertTrue(
                deleteStatus == 200 || deleteStatus == 204,
                "200 və ya 204 gözlənilirdi, gəldi: " + deleteStatus + " | Body: " + deleteRes.getBody().asString()
        );
    }

    @Test(groups = {"api", "faq", "negative"})
    public void deleteFaqWithoutTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_BY_ID_ENDPOINT))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz DELETE FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }

    @Test(groups = {"api", "faq", "negative"})
    public void deleteFaqWithInvalidTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_BY_ID_ENDPOINT))
                .header("Authorization", "Bearer invalid_token_12345")
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Etibarsız tokenlə DELETE FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}