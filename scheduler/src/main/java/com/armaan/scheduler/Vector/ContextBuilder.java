package com.armaan.scheduler.Vector;

import java.util.Map;

public class ContextBuilder {
    private final SearchResult[] searchResults;

    public ContextBuilder (SearchResult[] searchResults) {
        this.searchResults = searchResults;
    }

    public String build() {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < searchResults.length; ++i) {
            SearchResult sr = searchResults[i];
            VectorRecord vr = sr.getVectorRecord();
            Map<String, Object> md = vr.getMetadata();

            sb.append("Context Chunk #").append(i).append("\n");

            sb.append("Text: ").append(vr.getText()).append("\n");

            sb.append("Similarity: ").append(sr.getSimilarity()).append("\n");

            sb.append("Monitor ID: ").append(md.get("monitorId")).append("\n");

            sb.append("Snapshot ID: ").append(md.get("snapshotId")).append("\n");

            sb.append("URL: ").append(md.get("url")).append("\n");

            sb.append("Captured At: ").append(md.get("capturedAt")).append("\n\n");

            if (i < searchResults.length - 1) {
                sb.append("--------------------------------\n\n");
            }
        }

        return sb.toString();
    }
    
}
