package com.armaan.scheduler.Vector;

import java.time.Instant;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class IndexingService {
    private final VectorStore store;

    public IndexingService (VectorStore store) {
        this.store = store;
    }

    public void index(String text,  Map<String, Object> metadata) {
        if (!hasAllFields(metadata))
            throw new IllegalArgumentException("Metadata passed to IndexingService missing one or more required fields/fields were incorrect type.");
        
        TextChunker chunker = new TextChunker(text);
        List<String> chunks = chunker.chunkify();

        EmbeddingService embedService = new EmbeddingService(chunks);
        List<float[]> embeddings = embedService.generateEmbeddings();

        for (int i = 0; i < embeddings.size(); ++i) {
            Map<String, Object> vrMetadata = new HashMap<>(metadata);
            vrMetadata.put("chunkIndex", i);
            VectorRecord vr = new VectorRecord(UUID.randomUUID(), embeddings.get(i), vrMetadata, chunks.get(i));
            store.add(vr);
        }
    }

    private boolean hasAllFields(Map<String, Object> metadata) {
        if (metadata.get("monitorId") == null || !(metadata.get("monitorId") instanceof UUID) ||
            metadata.get("snapshotId") == null || !(metadata.get("snapshotId") instanceof UUID) ||
            metadata.get("url") == null || !(metadata.get("url") instanceof String ) ||
            metadata.get("contentHash") == null || !(metadata.get("contentHash") instanceof String) || 
            metadata.get("capturedAt") == null || !(metadata.get("capturedAt") instanceof Instant)    
        )
        {return false;}

        if (((String)metadata.get("url")).isBlank() ||
            ((String)metadata.get("contentHash")).isBlank()
        )
        {return false;}


        return true;
    }

    public void printAllRecords() {
        Collection<VectorRecord> records = store.getAll();
        for (VectorRecord vr : records) {
            System.out.println("\n================Vector Record===================");
            System.out.println("ID: " + vr.getId());
            System.out.println("Dimensions: " + vr.getDimensions());
            System.out.println("Metadata: " + vr.getMetadata());
            System.out.println("Text: " + vr.getText());
        }

        System.out.println("\nTotal Records: " + records.size());
    }
}
