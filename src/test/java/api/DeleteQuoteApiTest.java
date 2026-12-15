package api;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class DeleteQuoteApiTest {

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String QUOTES_ENDPOINT = "/parabola/quotes";
    private static final String SAMPLE_QUOTE_ID = System.getProperty("parabola.sample.quote.id", "999999");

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

    @Test(groups = {"api", "quotes", "positive"})
    public void deleteNonExistentQuoteShouldNotReturn5xx() throws Exception {
        String token = resolveToken();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + SAMPLE_QUOTE_ID))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 200 || statusCode == 204 || statusCode == 404,
                "200, 204 və ya 404 gözlənilirdi, gəldi: " + statusCode + " | Body: " + response.body()
        );
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void deleteQuoteWithoutTokenShouldReturn401Or403() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + SAMPLE_QUOTE_ID))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Tokensiz DELETE sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void deleteQuoteWithInvalidTokenShouldReturn401Or403() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + SAMPLE_QUOTE_ID))
                .header("Authorization", "Bearer invalid_token_12345")
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int statusCode = response.statusCode();

        Assert.assertTrue(
                statusCode == 401 || statusCode == 403,
                "Etibarsız tokenlə DELETE sorğusuna 401 və ya 403 gözlənilirdi, gəldi: " + statusCode
        );
    }
}