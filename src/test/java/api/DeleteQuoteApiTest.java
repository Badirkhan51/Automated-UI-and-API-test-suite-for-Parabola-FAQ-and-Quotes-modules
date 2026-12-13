package api;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DeleteQuoteApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTE_BY_ID_ENDPOINT = "/parabola/quotes/113";
    private static final String BEARER_TOKEN = "61bd6934237aae3e61358902f72ee2510e9983beb8a4b511e239377840a18980";

    @Test
    public void deleteQuoteEndpointShouldRespondWithoutServerError() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTE_BY_ID_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 204 || statusCode == 200 || statusCode == 404 || statusCode == 401,
                "Gözlənilməyən status kodu gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test
    public void deleteQuoteWithoutTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTE_BY_ID_ENDPOINT))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz DELETE sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }

    @Test
    public void deleteQuoteWithInvalidTokenShouldReturn401Or403() throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTE_BY_ID_ENDPOINT))
                .header("Authorization", "Bearer invalid_token_12345")
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Etibarsız tokenlə DELETE sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}