package com.openai.openAiChat.controller;

import lombok.Data;
import lombok.Getter;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.openai.openAiChat.service.openAiChatService;
import org.springframework.http.ResponseEntity;

import java.util.Map;


@RestController
@RequestMapping("/api/ai")
public class openAIChatController {

    private final openAiChatService openAIChatService;
    public openAIChatController(openAiChatService openAIChatService){
        this.openAIChatService = openAIChatService;
    }
    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody PromptRequest request){
        try {
            String reply = openAIChatService.ask(request.prompt);
            return ResponseEntity.ok(Map.of("reply", reply));
        } catch (Exception exception) {
            exception.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", exception.getMessage()));
        }
    }

    @Data
    static class PromptRequest{
        private String prompt;
    }

}
