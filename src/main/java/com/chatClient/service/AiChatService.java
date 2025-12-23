package com.chatClient.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.ai.openai.api.OpenAiApi;                          // <--- low-level Spring AI OpenAI client
import org.springframework.ai.openai.api.OpenAiApi.ChatCompletion;        // response record
import org.springframework.ai.openai.api.OpenAiApi.ChatCompletionRequest; // request record
import org.springframework.ai.openai.api.OpenAiApi.ChatCompletionMessage; // message record

import java.util.List;

/**
 * Simple wrapper that calls the Spring AI OpenAiApi client.
 * This will work with a Groq endpoint if you set spring.ai.openai.base-url to Groq's OpenAI-compatible endpoint.
 */
@Service
public class AiChatService {

    private final OpenAiApi openAiApi;

    /**
     * default-model is optional — you can also pass the model per-request.
     * Put a groq model id like "groq-1" in application.properties as spring.ai.openai.default-model
     */
    @Value("${spring.ai.openai.default-model:groq-1}")
    private String defaultModel;

    @Autowired
    public AiChatService(OpenAiApi openAiApi) {
        this.openAiApi = openAiApi;
    }

    public String chat(String prompt) {
        // Build a single-user message. Constructor order is: rawContent, role
        ChatCompletionMessage userMessage = new ChatCompletionMessage(prompt, ChatCompletionMessage.Role.USER);

        // Build request (messages, model, temperature)
        ChatCompletionRequest request = new ChatCompletionRequest(
                List.of(userMessage),
                defaultModel,
                0.7d // temperature
        );

        // Call the synchronous chat completion entity endpoint and extract body
        ResponseEntity<ChatCompletion> responseEntity = openAiApi.chatCompletionEntity(request);
        ChatCompletion completion = responseEntity.getBody();

        if (completion == null || completion.choices() == null || completion.choices().isEmpty()) {
            throw new IllegalStateException("No choices returned from model");
        }

        // The ChatCompletion.Choice contains a ChatCompletionMessage; its rawContent is the assistant reply.
        Object raw = completion.choices().get(0).message().rawContent();
        // according to docs the response message content is always a String, so cast:
        return raw == null ? "" : raw.toString();
    }
}
