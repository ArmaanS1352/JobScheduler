package com.armaan.scheduler.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class QueryService {
    private final String query;
    private final int k;
    private final Map<String, Object> conditions;
    private final VectorStore store;

    public QueryService (String query, Map<String, Object> conditions, int k, VectorStore store) {
        if (query == null || query.isBlank())
            throw new NullPointerException("Query was null or blank.");
        if (k <= 0)
            throw new IllegalArgumentException("K must be an integer greater than 0");
        this.query = query;
        this.conditions = conditions;
        this.k = k;
        this.store = store;
    }
    
    public SearchResult[] searchTopKByQuery() {
        List<String> queryAsList = new ArrayList<>();
        queryAsList.add(query);
        EmbeddingService embedService = new EmbeddingService(queryAsList);
        float[] embeddedQuery = embedService.generateEmbeddings().get(0);
        SearchResult[] res = new Search(store, k).topKRecordSearch(embeddedQuery, conditions);
        if (res == null) 
            return null;
        return res;
    }
}
