package api;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QuotesCrudApiTest {

    private static final String BASE_URL = System.getProperty(
            "parabola.base.url",
            System.getenv().getOrDefault("PARABOLA_BASE_URL", "https://test.parabola.az")
    );
    private static final String QUOTES_ENDPOINT = System.getProperty(
            "parabola.quotes.endpoint",
            System.getenv().getOrDefault("PARABOLA_QUOTES_ENDPOINT", "/parabola/quotes")
    );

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

    private HttpRequest.Builder authPost(String token, String url, String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void getAllQuotesShouldReturn200() throws Exception {
        String token = resolveToken();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        Assert.assertEquals(response.statusCode(), 200, "GET /quotes 200 qaytarmadı: " + response.body());
        Assert.assertFalse(response.body().isBlank(), "Quotes cavabı boş olmamalıdır");
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void createAndDeleteQuoteShouldSucceed() throws Exception {
        String token = resolveToken();
        String unique = String.valueOf(System.currentTimeMillis());
        String createBody = """
                {
                  "quoteText": "Test sitat %s",
                  "author": "Vafa Test",
                  "displayOrder": 99,
                  "active": true
                }
                """.formatted(unique);

        HttpResponse<String> createRes = httpClient.send(
                authPost(token, BASE_URL + QUOTES_ENDPOINT, createBody).build(),
                HttpResponse.BodyHandlers.ofString()
        );
        Assert.assertTrue(
                createRes.statusCode() == 200 || createRes.statusCode() == 201,
                "Sitat yaradılmadı. Status: " + createRes.statusCode() + " | Body: " + createRes.body()
        );

        String id = extractId(createRes.body());
        Assert.assertNotNull(id, "Yaradılan sitatın 'id' sahəsi tapılmadı: " + createRes.body());

        HttpRequest deleteReq = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + id))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .DELETE()
                .build();

        HttpResponse<String> deleteRes = httpClient.send(deleteReq, HttpResponse.BodyHandlers.ofString());
        Assert.assertTrue(
                deleteRes.statusCode() == 200 || deleteRes.statusCode() == 204,
                "Sitat silinmədi. Status: " + deleteRes.statusCode() + " | Body: " + deleteRes.body()
        );
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void createAndUpdateQuoteShouldReturn200() throws Exception {
        String token = resolveToken();
        String unique = String.valueOf(System.currentTimeMillis());
        String createBody = """
                {
                  "quoteText": "İlkin sitat %s",
                  "author": "Müəllif 1",
                  "displayOrder": 98,
                  "active": true
                }
                """.formatted(unique);

        HttpResponse<String> createRes = httpClient.send(
                authPost(token, BASE_URL + QUOTES_ENDPOINT, createBody).build(),
                HttpResponse.BodyHandlers.ofString()
        );
        Assert.assertTrue(
                createRes.statusCode() == 200 || createRes.statusCode() == 201,
                "İlkin sitat yaradılmadı. Status: " + createRes.statusCode() + " | Body: " + createRes.body()
        );

        String id = extractId(createRes.body());
        Assert.assertNotNull(id, "Yaradılan sitatın 'id' sahəsi tapılmadı: " + createRes.body());

        try {
            String updateBody = """
                    {
                      "quoteText": "Yenilənmiş sitat %s",
                      "author": "Müəllif 2",
                      "displayOrder": 98,
                      "active": false
                    }
                    """.formatted(unique);

            HttpRequest updateReq = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + id))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(updateBody))
                    .build();

            HttpResponse<String> updateRes = httpClient.send(updateReq, HttpResponse.BodyHandlers.ofString());
            Assert.assertEquals(updateRes.statusCode(), 200, "PUT yenilənmədi: " + updateRes.body());
        } finally {
            HttpRequest cleanup = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + id))
                    .header("Authorization", "Bearer " + token)
                    .DELETE()
                    .build();
            httpClient.send(cleanup, HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void getNonExistentQuoteShouldReturn404() throws Exception {
        String token = resolveToken();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/999999999"))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        Assert.assertEquals(
                response.statusCode(),
                404,
                "Mövcud olmayan ID üçün 404 gözlənilirdi, gəldi: " + response.statusCode() + " | Body: " + response.body()
        );
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void createQuoteWithInvalidJsonShouldReturn400Or415() throws Exception {
        String token = resolveToken();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{invalid-json"))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int code = response.statusCode();
        Assert.assertTrue(
                code == 400 || code == 415,
                "Yanlış JSON üçün 400 və ya 415 gözlənilirdi, gəldi: " + code + " | Body: " + response.body()
        );
    }

    private String extractId(String body) {
        if (body == null) return null;
        Matcher m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(body);
        return m.find() ? m.group(1) : null;
    }
}