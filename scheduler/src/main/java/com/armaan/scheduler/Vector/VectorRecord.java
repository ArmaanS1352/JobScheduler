package com.armaan.scheduler.Vector;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;



public class VectorRecord {
    private final UUID id;
    private final float[] vector;
    private final Map<String, Object> metadata;
    private final String text;

    public VectorRecord(UUID id, float[] vector, Map<String, Object> metadata, String text) {
        if (id == null || vector == null || vector.length == 0 || metadata == null) {
            throw new IllegalArgumentException("A field was null or empty");
        }

        this.id = id;
        this.vector = vector.clone();
        this.metadata = Collections.unmodifiableMap(new HashMap<>(metadata));
        this.text = text;
    }

    public UUID getId() {return id;}
    public float[] getVector() {return vector.clone();}
    public int getDimensions() {return vector.length;}
    public Map<String, Object> getMetadata() {return metadata;}
    public String getText() {return text;}
}
