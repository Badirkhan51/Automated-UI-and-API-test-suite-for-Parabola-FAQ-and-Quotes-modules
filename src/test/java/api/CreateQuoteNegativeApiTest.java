package api;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CreateQuoteNegativeApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTES_ENDPOINT = "/parabola/quotes";
    private static final String BEARER_TOKEN = "61bd6934237aae3e61358902f72ee2510e9983beb8a4b511e239377840a18980";

    @Test
    public void createQuoteWithBlankFieldsShouldReturn400AndValidationErrors() throws Exception {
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
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        Assert.assertEquals(
                response.statusCode(),
                400,
                "400 Bad Request gözlənilirdi, gəldi: " + response.statusCode() + " | Body: " + response.body()
        );

        String body = response.body();
        Assert.assertFalse(body.isBlank(), "Xəta cavabı boş olmamalıdır");
        Assert.assertTrue(
                body.contains("Sitat mətni məcburidir") || body.contains("quoteText"),
                "Cavabda 'quoteText' validation xətası tapılmadı: " + body
        );
        Assert.assertTrue(
                body.contains("Müəllif məcburidir") || body.contains("author"),
                "Cavabda 'author' validation xətası tapılmadı: " + body
        );
    }

    @Test
    public void createQuoteWithoutTokenShouldReturn401Or403() throws Exception {
        String payload = """
                {
                  "quoteText": "Tokensiz sitat testi",
                  "author": "Test Müəllifi",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz sorğuya 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}