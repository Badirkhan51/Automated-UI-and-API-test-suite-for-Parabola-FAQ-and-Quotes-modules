package api;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class QuotesCrudApiTest {

    private static final String BASE_URL = "https://test.parabola.az";
    private static final String QUOTES_ENDPOINT = "/parabola/quotes";
    private static final String BEARER_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI0MiIsImlhdCI6MTc5NzE4NjcxNSwiZXhwIjoxNzk3MTkzOTE1LCJyb2xlIjoiQURNSU4iLCJhdiI6MTEsImdyYWRlIjoxMSwicmVnaXN0ZXJlZEF0IjoxNzk2NTc2NDA1MjY4LCJlbWFpbCI6InZhZmEuaXNnYW5kYXJAbWFpbC5ydSJ9.NlMjfTR_b9MDJv7vRzfLLAMSjICsP5Yf_Z-tycY-TkQ";

    private HttpClient client() {
        return HttpClient.newHttpClient();
    }

    private HttpRequest.Builder authPost(String url, String json) {
        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json));
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void getAllQuotesShouldReturn200() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client().send(request, HttpResponse.BodyHandlers.ofString());
        Assert.assertEquals(response.statusCode(), 200, "GET /quotes 200 qaytarmadı: " + response.body());
        Assert.assertFalse(response.body().isBlank(), "Quotes cavabı boş olmamalıdır");
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void createAndDeleteQuoteShouldSucceed() throws Exception {
        String unique = String.valueOf(System.currentTimeMillis());
        String createBody = """
                {
                  "quoteText": "Test sitat %s",
                  "author": "Vafa Test",
                  "displayOrder": 99,
                  "active": true
                }
                """.formatted(unique);

        HttpResponse<String> createRes = client().send(
                authPost(BASE_URL + QUOTES_ENDPOINT, createBody).build(),
                HttpResponse.BodyHandlers.ofString()
        );
        Assert.assertTrue(
                createRes.statusCode() == 200 || createRes.statusCode() == 201,
                "Sitat yaradılmadı. Status: " + createRes.statusCode() + " | Body: " + createRes.body()
        );

        String id = extractId(createRes.body());
        if (id != null) {
            HttpRequest deleteReq = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + id))
                    .header("Authorization", "Bearer " + BEARER_TOKEN)
                    .header("Accept", "application/json")
                    .DELETE()
                    .build();

            HttpResponse<String> deleteRes = client().send(deleteReq, HttpResponse.BodyHandlers.ofString());
            Assert.assertTrue(
                    deleteRes.statusCode() == 200 || deleteRes.statusCode() == 204,
                    "Sitat silinmədi. Status: " + deleteRes.statusCode()
            );
        }
    }

    @Test(groups = {"api", "quotes", "positive"})
    public void createAndUpdateQuoteShouldReturn200() throws Exception {
        String unique = String.valueOf(System.currentTimeMillis());
        String createBody = """
                {
                  "quoteText": "İlkin sitat %s",
                  "author": "Müəllif 1",
                  "displayOrder": 98,
                  "active": true
                }
                """.formatted(unique);

        HttpResponse<String> createRes = client().send(
                authPost(BASE_URL + QUOTES_ENDPOINT, createBody).build(),
                HttpResponse.BodyHandlers.ofString()
        );
        Assert.assertTrue(createRes.statusCode() == 200 || createRes.statusCode() == 201);

        String id = extractId(createRes.body());
        if (id != null) {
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
                    .header("Authorization", "Bearer " + BEARER_TOKEN)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(updateBody))
                    .build();

            HttpResponse<String> updateRes = client().send(updateReq, HttpResponse.BodyHandlers.ofString());
            Assert.assertEquals(updateRes.statusCode(), 200, "PUT yenilənmədi: " + updateRes.body());

            HttpRequest cleanup = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/" + id))
                    .header("Authorization", "Bearer " + BEARER_TOKEN)
                    .DELETE()
                    .build();
            client().send(cleanup, HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void getNonExistentQuoteShouldReturn404Or500() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT + "/999999999"))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client().send(request, HttpResponse.BodyHandlers.ofString());
        int code = response.statusCode();
        Assert.assertTrue(
                code == 404 || code == 500,
                "Mövcud olmayan ID üçün 404 və ya 500 gözlənilirdi, gəldi: " + code
        );
    }

    @Test(groups = {"api", "quotes", "negative"})
    public void createQuoteWithInvalidJsonShouldReturn400Or415() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + QUOTES_ENDPOINT))
                .header("Authorization", "Bearer " + BEARER_TOKEN)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{invalid-json"))
                .build();

        HttpResponse<String> response = client().send(request, HttpResponse.BodyHandlers.ofString());
        int code = response.statusCode();
        Assert.assertTrue(code == 400 || code == 415 || code == 500, "Gözlənilməyən status: " + code);
    }

    private String extractId(String body) {
        if (body == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(body);
        return m.find() ? m.group(1) : null;
    }
}