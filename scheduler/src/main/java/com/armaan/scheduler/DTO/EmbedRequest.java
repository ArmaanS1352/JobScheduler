package com.armaan.scheduler.DTO;

import java.util.List;

public record EmbedRequest(String model, List<String> input) {}  