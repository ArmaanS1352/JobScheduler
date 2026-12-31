package com.armaan.scheduler.Vector;

import java.util.ArrayList;
import java.util.List;

public class TextChunker {
    private final String websiteText;
    private final int chunkSize;
    private final int chunkOverlap;

    public TextChunker(String websiteText) {
        if (websiteText == null || websiteText.length() == 0)
            throw new NullPointerException("Null or empty websiteText provided to TextChunker.");
        this.websiteText = websiteText;
        chunkSize = 500;
        chunkOverlap = 50;
    }

    /*public TextChunker(String websiteText, int chunkSize, int chunkOverlap) {
        this.websiteText = websiteText;
        this.chunkSize = chunkSize;
        this.chunkOverlap = chunkOverlap;
    }*/

    public List<String> chunkify() {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < websiteText.length()) {
            int end = Math.min(start + chunkSize, websiteText.length());
            String sub = websiteText.substring(start, end);
            chunks.add(sub);
            if (end == websiteText.length()) break;
            start += chunkSize - chunkOverlap;
        }

        return chunks;
    }
}
