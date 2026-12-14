package com.armaan.scheduler.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Service
public class OllamaAiService implements AiService{
    @Value("${ollama.base-url}")
    private String baseUrl;
    @Value("${ollama.model}")
    private String model;

    public String generateResponse (String instructions, String input) throws Exception {
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", instructions);

        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", input);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(systemMessage);
        messages.add(userMessage);

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("model", model);
        requestMap.put("stream", false);
        requestMap.put("messages", messages);



        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestMap, headers);

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(60000 * 5);
        factory.setConnectTimeout(5000);
        
        RestTemplate rt = new RestTemplate(factory);
        Map response;

        try {
            response = rt.postForObject(baseUrl + "/api/chat", entity, Map.class);
        } catch (ResourceAccessException e) {
            throw new IllegalStateException("Unable to connect to Ollama, make sure Ollama is running.", e);
        } catch (HttpClientErrorException e) {
            throw new IllegalStateException("Ollama returned an error. Check that configured model is installed.", e);
        }



        Map<String, Object> message = (Map<String, Object>) response.get("message");
        String content = (String) message.get("content");
        return content;
    }




    public String extractText (String html) {
        Document doc = Jsoup.parse(html);
        doc.select("script, style, nav, footer, header, noscript, svg").remove();
        return doc.body().text();
    }
}
