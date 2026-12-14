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
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class GetFaqsApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String FAQ_ENDPOINT = "/parabola/faq";
    private static final String BEARER_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI0MiIsImlhdCI6MTc5NzE5MjgwMiwiZXhwIjoxNzk3MjAwMDAyLCJyb2xlIjoiQURNSU4iLCJhdiI6MTEsImdyYWRlIjoxMSwicmVnaXN0ZXJlZEF0IjoxNzk2NTc2NDA1MjY4LCJlbWFpbCI6InZhZmEuaXNnYW5kYXJAbWFpbC5ydSJ9.ahOlEyDZ1w5b2781cILKP6X8wlTyml8-ilMxqE0oUbo";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test(groups = {"api", "faq", "positive"})
    public void getAllFaqsShouldReturn200AndList() {
        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .accept(ContentType.JSON)
                .when()
                .get(FAQ_ENDPOINT);

        Assert.assertEquals(
                response.getStatusCode(),
                200,
                "200 OK gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
        );

        List<?> faqs = response.jsonPath().getList("$");
        Assert.assertNotNull(faqs, "FAQ siyahısı null olmamalıdır");
        Assert.assertTrue(faqs.size() > 0, "FAQ siyahısı boş olmamalıdır");

        Map<?, ?> firstFaq = (Map<?, ?>) faqs.get(0);
        Assert.assertNotNull(firstFaq.get("id"), "İlk FAQ-ın 'id' sahəsi null olmamalıdır");
        Assert.assertNotNull(firstFaq.get("question"), "İlk FAQ-ın 'question' sahəsi null olmamalıdır");
        Assert.assertNotNull(firstFaq.get("answer"), "İlk FAQ-ın 'answer' sahəsi null olmamalıdır");
        if (firstFaq.containsKey("displayOrder")) {
            Assert.assertNotNull(firstFaq.get("displayOrder"), "İlk FAQ-ın 'displayOrder' sahəsi null olmamalıdır");
        }
        if (firstFaq.containsKey("active")) {
            Assert.assertNotNull(firstFaq.get("active"), "İlk FAQ-ın 'active' sahəsi null olmamalıdır");
        }
        if (firstFaq.containsKey("createdAt")) {
            Assert.assertNotNull(firstFaq.get("createdAt"), "İlk FAQ-ın 'createdAt' sahəsi null olmamalıdır");
        }
    }

    @Test(groups = {"api", "faq", "negative"})
    public void getFaqsWithoutTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_ENDPOINT))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }

    @Test(groups = {"api", "faq", "negative"})
    public void getFaqsWithInvalidTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + FAQ_ENDPOINT))
                .header("Authorization", "Bearer invalid_token_12345")
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Etibarsız tokenlə FAQ sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}