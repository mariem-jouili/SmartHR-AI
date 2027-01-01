
package com.smarthr.hragentservice.controller;

import com.smarthr.hragentservice.dto.ChatRequest;
import com.smarthr.hragentservice.dto.ChatResponse;
import com.smarthr.hragentservice.service.AgentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    private final AgentService agentService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            @RequestBody ChatRequest request) {

        if (request.getMessage() == null
                || request.getMessage().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Message must not be empty"
            );
        }

        String conversationId = request.getConversationId();

        if (conversationId == null
                || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        String response = agentService.chat(
                request.getMessage(),
                conversationId
        );

        return ResponseEntity.ok(
                new ChatResponse(response, conversationId)
        );
    }
}
