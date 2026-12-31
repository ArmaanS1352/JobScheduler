package com.armaan.scheduler.Vector;

public class SearchResult {
    private VectorRecord vectorRecord;
    private float similarity;

    public SearchResult (VectorRecord vectorRecord, float similarity) {
        this.vectorRecord = vectorRecord;
        this.similarity = similarity;
    }

    public VectorRecord getVectorRecord() {return vectorRecord;}
    public float getSimilarity() {return similarity;}
}
