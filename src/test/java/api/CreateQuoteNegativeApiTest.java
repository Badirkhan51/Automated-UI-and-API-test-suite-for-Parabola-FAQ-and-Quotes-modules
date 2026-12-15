package api;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class CreateQuoteNegativeApiTest {

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String QUOTES_ENDPOINT = "/parabola/quotes";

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

    @Test(groups = {"api", "quotes", "negative"})
    public void createQuoteWithBlankFieldsShouldReturn400AndValidationErrors() throws Exception {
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
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(blankPayload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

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

    @Test(groups = {"api", "quotes", "negative"})
    public void createQuoteWithoutTokenShouldReturn401Or403() throws Exception {
        String payload = """
                {
                  "quoteText": "Tokensiz sitat testi",
                  "author": "Test Müəllifi",
                  "displayOrder": 99,
                  "active": true
                }
                """;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz sorğuya 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}