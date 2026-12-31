package com.armaan.scheduler.Vector;

import java.util.List;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import com.armaan.scheduler.DTO.EmbedRequest;
import com.armaan.scheduler.DTO.EmbedResponse;

public class EmbeddingService {
    private final String url;
    private final String model;
    private final List<String> chunks;

    public EmbeddingService (List<String> chunks) {
        url = "http://localhost:11434/api/embed";
        model = "nomic-embed-text";
        if (chunks == null || chunks.isEmpty())
            throw new NullPointerException("Chunks list passed to EmbeddingService was null or empty.");
        this.chunks = chunks;
    }

    public List<float[]> generateEmbeddings() {
        EmbedRequest er = new EmbedRequest(model, chunks);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<EmbedRequest> entity = new HttpEntity<EmbedRequest>(er, headers);

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(20000);

        RestTemplate rt = new RestTemplate(factory);
        EmbedResponse response;
        
        try {
            response = rt.postForObject(url, entity, EmbedResponse.class);
        } catch(ResourceAccessException e) 
            {throw new IllegalStateException("Unable to connect to Ollama, make sure it is running.", e);}
          catch(RestClientResponseException e) 
            {throw new IllegalStateException("Ollama returned an error, make sure the configured model is installed.", e);}

        return response.embeddings() != null ? response.embeddings() : null;
    }

    /*public static void main(String[] args) {
        List<String> test = new ArrayList<>();
        test.add("The cat is sleeping on the couch.");
        test.add("A kitten is resting on a sofa.");
        test.add("The stock market experienced a significant decline.");

        EmbeddingService embedService = new EmbeddingService(test);
        List<float[]> res = embedService.generateEmbeddings();
        VectorStore store = new VectorStore(768);
        System.out.println(store.vectorCosineSimilarity(res.get(0), res.get(1)));
        System.out.println(store.vectorCosineSimilarity(res.get(0), res.get(2)));
        System.out.println(store.vectorCosineSimilarity(res.get(1), res.get(2)));
    }*/
}
