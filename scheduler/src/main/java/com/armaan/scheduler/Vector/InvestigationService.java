package com.armaan.scheduler.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.armaan.scheduler.service.OllamaAiService;

@Service
public class InvestigationService {
    private final VectorStore store;
    private final OllamaAiService aiService;

    public InvestigationService (VectorStore store, OllamaAiService aiService) {
        this.store = store;
        this.aiService = aiService;
    }
    
    public String investigate (String query, UUID monitorId, int k) throws Exception{
        Map<String, Object> conditions = new HashMap<>();
        conditions.put("monitorId", monitorId);

        QueryService queryService = new QueryService(query, conditions, k, store);
        SearchResult[] searchResults = queryService.searchTopKByQuery();

        ContextBuilder contextBuilder = new ContextBuilder(searchResults);
        String context = contextBuilder.build();

        String instructions = """
            Answer the user's question using the provided website information.

            Only use information supported by the retrieved context.
            If the context does not contain enough information to answer,
            clearly state that you cannot determine the answer from the available information.

            Do not invent facts or claim that information exists in the context
            when it does not.
            """;
        
        String input = """
            User question:
            %s

            Retrieved Website Context:
            %s
            """.formatted(query, context);
        
        return aiService.generateResponse(instructions, input);
    }
}
