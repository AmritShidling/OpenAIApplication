package com.openai.openAiChat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class openAiChatService {
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String apiKey = System.getenv("OPENAI_API_KEY");

    public String ask(String prompt) throws Exception{
        if(apiKey == null || apiKey.isBlank()){
            throw new IllegalStateException("OPENAI_API_KEY not set as env variable");
        }
        Map<String, Object> body = Map.of(
                "model","gpt-3.5-turbo",
                "message", List.of(Map.of("role","user", "content", prompt)),
                "max_token", 500
        );
        String requestBody = mapper.writeValueAsString(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(OPENAI_API_URL))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() / 100 != 2){
            throw  new RuntimeException("OpenAI API error: "+ response.statusCode() + " "+response.body());
        }
        Map<String, Object> json = mapper.readValue(response.body(), new TypeReference<>() { });
        List<?> choices = (List<?>)json.get("choices");
        if(choices == null || choices.isEmpty()) return "";
        Map<? , ?> firstChoice = (Map<?, ?>) choices.get(0);
        Object messageObj = firstChoice.get("message");
        if(messageObj instanceof  Map<?,?> messageMap){
            Object content = messageMap.get("content");
            return content == null ? "" : content.toString();
        }
        return "";
    }

}
