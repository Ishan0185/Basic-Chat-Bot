package com.chatClient.controller;

import com.chatClient.model.dto.ChatRequest;
import com.chatClient.model.dto.ChatResponse;
import com.chatClient.service.AiChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final AiChatService aiChatService;

    public ChatController(AiChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String reply = aiChatService.chat(request.prompt());
        return new ChatResponse(reply);
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
