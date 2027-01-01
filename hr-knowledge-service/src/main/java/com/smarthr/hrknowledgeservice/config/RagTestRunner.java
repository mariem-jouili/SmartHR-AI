
package com.smarthr.hrknowledgeservice.config;

import com.smarthr.hrknowledgeservice.service.RagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class RagTestRunner implements CommandLineRunner {

    private final RagService ragService;

    @Override
    public void run(String... args) {

        String question =
                "Combien de jours de télétravail sont autorisés ?";

        String result = ragService.searchKnowledgeBase(question);

        log.info("Question: {}", question);
        log.info("RAG result:\n{}", result);
    }
}
