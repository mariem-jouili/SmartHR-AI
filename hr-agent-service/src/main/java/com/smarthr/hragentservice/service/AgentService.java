
package com.smarthr.hragentservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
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

        log.info("Processing HR request");

        String response = chatClient.prompt()
                .user(message.trim())
                .advisors(advisor -> advisor.param(
                        org.springframework.ai.chat.memory
                                .ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .call()
                .content();

        if (response == null || response.isBlank()) {
            return "Désolé, aucune réponse n'a été générée.";
        }

        log.info("HR response generated successfully");

        return response;
    }
}
