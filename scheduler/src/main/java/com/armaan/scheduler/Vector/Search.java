package com.armaan.scheduler.Vector;

import java.util.Collection;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Map.Entry;

public class Search {
    private final VectorStore store;
    private final int k;

    public Search (VectorStore store, int k) {
        if (k <= 0)
            throw new IllegalArgumentException("K must be greater than 0");
        if (store == null)
            throw new NullPointerException("Passed vectorstore was null");
        this.store = store;
        this.k = k;
    }

    public SearchResult[] topKRecordSearch(float[] query, Map<String, Object> conditions) {
        PriorityQueue<SearchResult> minHeap = new PriorityQueue<>(
            (a, b) -> Float.compare(a.getSimilarity(), b.getSimilarity())
        );

        Collection<VectorRecord> records = store.getAll();
        for (VectorRecord r : records) {
            if (conditions != null && !conditions.isEmpty() && !match(conditions, r)) continue;
            float[] v = r.getVector();
            float similarity = store.vectorCosineSimilarity(query, v);

            minHeap.offer(new SearchResult(r, similarity));
            if (minHeap.size() > k)
                minHeap.poll();
        }

        SearchResult[] res = new SearchResult[minHeap.size()];
        while (!minHeap.isEmpty()) 
            res[minHeap.size() - 1] = minHeap.poll();

        return res;
    }
    
    private boolean match (Map<String, Object> conditions, VectorRecord r) {
        Map<String, Object> vMetadata = r.getMetadata();
        for (Entry<String, Object> e : conditions.entrySet()) {
            Object vData = vMetadata.get(e.getKey());
            if (!e.getValue().equals(vData))
                return false;
        }

        return true;
    } 

    /*public static void main(String[] args) {
        int max = 10;
        VectorStore store = new VectorStore(2);
        for (int i = 1; i <= max; ++i) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("monitorId", 100);
            if (i > max/2)
                metadata.put("monitorId", 200);
            VectorRecord r = new VectorRecord(UUID.randomUUID(), new float[] {i, max - i + 1}, metadata);
            store.add(r);
        }
        
        Search s = new Search(store, 5);
        Map<String, Object> conditions = new HashMap<>();
        conditions.put("monitorId", 100);
        SearchResult[] res = s.topKRecordSearch(new float[] {1, 1}, conditions);
        for (SearchResult r : res) {
            System.out.println("Similarity: " + r.getSimilarity() + "  " + "Vector: " + Arrays.toString(r.getVectorRecord().getVector()));
        }
    }*/
    
}
