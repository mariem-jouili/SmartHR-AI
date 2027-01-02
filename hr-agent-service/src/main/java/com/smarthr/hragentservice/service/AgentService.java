package com.smarthr.hragentservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@SuppressWarnings("removal")
public class AgentService {

    private final ChatClient chatClient;

    public String chat(String message, String conversationId) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message must not be empty");
        }

        if (conversationId == null || conversationId.isBlank()) {
            throw new IllegalArgumentException(
                    "Conversation ID must not be empty");
        }

        log.info("Processing HR request - Conversation ID: {}",
                conversationId);

        String response = chatClient.prompt()
                .user(message.trim())
                .advisors(advisor -> advisor.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .call()
                .content();

        if (response == null || response.isBlank()) {
            log.warn("Empty response - Conversation ID: {}",
                    conversationId);

            return "Désolé, aucune réponse n'a été générée.";
        }

        log.info("HR response generated - Conversation ID: {}",
                conversationId);

        return response;
    }
}