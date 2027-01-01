
package com.smarthr.hrknowledgeservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final VectorStore vectorStore;

    private static final int TOP_K = 5;
    private static final double SIMILARITY_THRESHOLD = 0.7;

    public List<Document> searchDocuments(String question) {

        if (question == null || question.isBlank()) {
            return List.of();
        }

        log.info("Searching HR documents: {}", question);

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question.strip())
                .topK(TOP_K)
                .similarityThreshold(SIMILARITY_THRESHOLD)
                .build();

        List<Document> matches =
                vectorStore.similaritySearch(searchRequest);

        if (matches == null || matches.isEmpty()) {
            log.info("No relevant chunks found.");
            return List.of();
        }

        List<Document> results = matches.stream()
                .filter(document -> document != null
                        && StringUtils.hasText(document.getText()))
                .toList();

        log.info("Relevant chunks found: {}", results.size());

        int rank = 1;

        for (Document document : results) {

            log.info(
                    "Rank: {} | Source: {} | Score: {}",
                    rank++,
                    document.getMetadata().get("source"),
                    document.getScore()
            );

            log.info("Passage:\n{}", document.getText());
        }

        return results;
    }

    public String searchKnowledgeBase(String question) {

        List<Document> documents = searchDocuments(question);

        if (documents.isEmpty()) {
            return "Aucune information pertinente trouvée.";
        }

        StringBuilder context = new StringBuilder();

        for (Document document : documents) {

            Object source = document.getMetadata().get("source");

            context.append("Source: ")
                    .append(source instanceof String name
                            && !name.isBlank()
                            ? name
                            : "Source inconnue")
                    .append("\n");

            context.append("Passage: ")
                    .append(document.getText())
                    .append("\n\n");
        }

        return context.toString();
    }
}
