
package com.smarthr.hrknowledgeservice.mcp;

import com.smarthr.hrknowledgeservice.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KnowledgeTools {

    private final RagService ragService;

    @McpTool(
            name = "searchKnowledgeBase",
            description = """
                    Search the company's HR knowledge base.
                    Use this tool for questions about leave policies,
                    remote work, internal regulations and training.
                    Returns relevant document passages with their sources.
                    """
    )
    public String searchKnowledgeBase(
            @McpToolParam(
                    description = "The HR question to search for",
                    required = true
            )
            String question
    ) {
        return ragService.searchKnowledgeBase(question);
    }
}
