package com.armaan.scheduler.Vector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class VectorStore {
    private final int dimensions = 768;
    private final Map<UUID, VectorRecord> records;

    public VectorStore () {
        records = new ConcurrentHashMap<>();
    }

    public boolean add (VectorRecord v) {
        if (v.getDimensions() != dimensions) {
            return false;
        }

        return records.putIfAbsent(v.getId(), v) == null;
    }

    public Optional<VectorRecord> getById(UUID id) {
        return Optional.ofNullable(records.get(id));
    }

    public Collection<VectorRecord> getAll() {
        return new ArrayList<>(records.values());
    }

    public boolean remove (UUID id) {
        return records.remove(id) != null;
    }

    public float vectorCosineSimilarity (float[] v1, float[] v2) {
        if (v1 == null || v2 == null)
            throw new NullPointerException("One or more vectors were null");
        if (v1.length != dimensions || v2.length != dimensions)
            throw new IllegalArgumentException("One or more vectors' lengths did not match needed dimensionality.");

        double dotProduct = 0;
        double v1Mag = 0, v2Mag = 0;
        for (int i = 0; i < v1.length; ++i) {
            dotProduct += (v1[i] * v2[i]);
            v1Mag += (v1[i] * v1[i]);
            v2Mag += (v2[i] * v2[i]);
        }

        if (v1Mag == 0 || v2Mag == 0) {
            throw new IllegalArgumentException("One or more vectors was a zero vector");
        }

        v1Mag = Math.sqrt(v1Mag);
        v2Mag = Math.sqrt(v2Mag);
        return (float) (dotProduct / (v1Mag * v2Mag));
    }
}
