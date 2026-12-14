package com.armaan.scheduler.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.armaan.scheduler.DTO.AiRequest;
import com.armaan.scheduler.service.AiService;

@RestController
@RequestMapping("/ai")
public class AiController {
    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/test")
    public String testAI (@RequestBody AiRequest request) throws Exception {
        return aiService.generateResponse(request.instructions(), request.input());
    }
}
