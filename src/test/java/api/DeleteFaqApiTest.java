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

import static io.restassured.RestAssured.given;

public class DeleteFaqApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String FAQ_BY_ID_ENDPOINT = "/parabola/faq/105";
    private static final String BEARER_TOKEN = "61bd6934237aae3e61358902f72ee2510e9983beb8a4b511e239377840a18980";

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
    }

    @Test
    public void deleteFaqShouldReturn204NoContent() {
        Response response = given()
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .accept(ContentType.JSON)
                .when()
                .delete(FAQ_BY_ID_ENDPOINT);

        Assert.assertEquals(
                response.getStatusCode(),
                204,
                "204 No Content gözlənilirdi, gəldi: " + response.getStatusCode() + " | Body: " + response.getBody().asString()
        );
    }

    @Test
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

    @Test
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