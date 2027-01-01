package com.smarthr.hrknowledgeservice.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class RagServiceTest {
    private final VectorStore store = mock(VectorStore.class);
    private final RagService service = new RagService(store);

    @Test
    void ignoresBlankQuestions() {
        assertEquals(List.of(), service.searchDocuments("  "));
        assertEquals(List.of(), service.searchDocuments(null));
        verifyNoInteractions(store);
    }

    @Test
    void handlesMissingResults() {
        when(store.similaritySearch(any(SearchRequest.class))).thenReturn(null);
        assertEquals("Aucune information pertinente trouvée.", service.searchKnowledgeBase("Congés"));
    }

    @Test
    void formatsOnlyUsablePassages() {
        when(store.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(
                new Document("  "), new Document("Premier", Map.of("source", "rh.txt")),
                new Document("Second")));
        assertEquals("Source: rh.txt\nPassage: Premier\n\nSource: Source inconnue\nPassage: Second\n\n",
                service.searchKnowledgeBase("Congés"));
    }
}
