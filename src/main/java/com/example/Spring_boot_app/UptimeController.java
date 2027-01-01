package com.example.Spring_boot_app;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;

@RestController
@RequestMapping("/api")
public class UptimeController {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @GetMapping("/ping")
    public Map<String, Object> checkWebsite(@RequestParam String url) {
        String targetUrl = url.startsWith("http") ? url : "https://" + url;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", targetUrl);

        long start = System.currentTimeMillis();
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(targetUrl))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            HttpResponse<Void> res = client.send(req, HttpResponse.BodyHandlers.discarding());
            long latency = System.currentTimeMillis() - start;

            result.put("status", res.statusCode() < 400 ? "UP" : "DOWN");
            result.put("httpCode", res.statusCode());
            result.put("latencyMs", latency);
        } catch (Exception e) {
            result.put("status", "DOWN");
            result.put("error", e.getMessage());
        }
        return result;
    }
}