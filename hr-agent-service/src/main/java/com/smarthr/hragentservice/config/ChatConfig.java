
package com.smarthr.hragentservice.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
@SuppressWarnings("removal")
public class ChatConfig {

    @Value("classpath:prompts/hr-system-prompt.txt")
    private Resource systemPrompt;

    @Bean
    public org.springframework.ai.chat.memory.ChatMemory chatMemory() {
        return org.springframework.ai.chat.memory.MessageWindowChatMemory
                .builder()
                .maxMessages(20)
                .build();
    }

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            org.springframework.ai.chat.memory.ChatMemory chatMemory,
            SyncMcpToolCallbackProvider toolProvider) {

        return builder
                .defaultSystem(systemPrompt)
                .defaultTools(toolProvider)
                .defaultAdvisors(
                        org.springframework.ai.chat.client.advisor
                                .MessageChatMemoryAdvisor
                                .builder(chatMemory)
                                .build()
                )
                .build();
    }
}
