
package com.smarthr.hrknowledgeservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final VectorStore vectorStore;

    public List<Document> searchDocuments(String question) {

        if (question == null || question.isBlank()) {
            return List.of();
        }

        log.info("Searching HR documents: {}", question);

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(3)
                .similarityThreshold(0.5)
                .build();

        List<Document> results =
                vectorStore.similaritySearch(searchRequest);

        log.info("Relevant chunks found: {}", results.size());

        return results;
    }

    public String searchKnowledgeBase(String question) {

        List<Document> documents = searchDocuments(question);

        if (documents.isEmpty()) {
            return "Aucune information pertinente trouvée.";
        }

        StringBuilder context = new StringBuilder();

        for (Document document : documents) {

            context.append("Source: ")
                    .append(document.getMetadata().get("source"))
                    .append("\n");

            context.append("Passage: ")
                    .append(document.getText())
                    .append("\n\n");
        }

        return context.toString();
    }
}
