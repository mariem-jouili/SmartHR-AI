package com.smarthr.hrknowledgeservice.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class DocumentLoader implements CommandLineRunner {

    private final VectorStore vectorStore;

    @Override
    public void run(String... args) throws Exception {

        log.info("Starting HR documents indexing");

        PathMatchingResourcePatternResolver resolver =
                new PathMatchingResourcePatternResolver();

        Resource[] resources = resolver.getResources(
                "classpath:documents/*.txt"
        );

        if (resources.length == 0) {
            throw new IllegalStateException(
                    "No HR documents found"
            );
        }

        List<Document> documents = new ArrayList<>();

        for (Resource resource : resources) {

            String filename = resource.getFilename();

            if (filename == null || filename.isBlank()) {
                log.warn("Skipping document without filename");
                continue;
            }

            String content = resource.getContentAsString(
                    StandardCharsets.UTF_8
            );

            String[] chunks = content
                    .replace("\r\n", "\n")
                    .replace("\r", "\n")
                    .split("(?m)(?=^\\d+\\.\\s+)");

            int chunkIndex = 0;

            for (String chunk : chunks) {

                if (chunk.isBlank()) {
                    continue;
                }

                chunkIndex++;

                Document document = new Document(
                        chunk.trim(),
                        Map.of(
                                "source", filename,
                                "chunk_index", chunkIndex
                        )
                );

                documents.add(document);
            }

            log.debug(
                    "Loaded: {} | Chunks: {}",
                    filename,
                    chunkIndex
            );
        }

        if (documents.isEmpty()) {
            throw new IllegalStateException(
                    "No valid HR document chunks found"
            );
        }

        vectorStore.add(documents);

        log.info("HR documents indexed successfully");
        log.info("Total files discovered: {}", resources.length);
        log.info("Total chunks indexed: {}", documents.size());
    }
}