package com.stanchat.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Primary
@Component
@Profile("!test")
public class GeminiFlashClient implements LLMClient {
    @Value("${llm.endpoint}")
    private String endpoint;
    @Value("${llm.apiKey}")
    private String apiKey;
    @Value("${llm.model}")
    private String model;

    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Override
    public String generate(String prompt, Map<String, Object> options) throws Exception {
        Map<String,Object> body = new HashMap<>();
        body.put("prompt", prompt);
        body.put("model", model);
        body.put("temperature", options.getOrDefault("temperature",0.7));
        body.put("max_tokens", options.getOrDefault("max_tokens",300));
        String req = mapper.writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type","application/json")
                .header("Authorization","Bearer "+apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(req))
                .build();

        HttpResponse<String> resp = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() >=200 && resp.statusCode()<300) {
            JsonNode root = mapper.readTree(resp.body());
            if (root.has("completion")) return root.get("completion").asText();
            if (root.has("choices") && root.get("choices").isArray()) return root.get("choices").get(0).toString();
            return resp.body();
        } else {
            throw new RuntimeException("Gemini API error: "+resp.statusCode()+" - "+resp.body());
        }
    }
}
