package com.kumbarakala.model;

import java.util.List;

// ── Request ──────────────────────────────────────────────────────────────────

public class GeminiRequest {
    public List<Content> contents;
    public GenerationConfig generationConfig;

    public GeminiRequest(String prompt) {
        this.contents = List.of(new Content(prompt));
        this.generationConfig = new GenerationConfig();
    }

    public static class Content {
        public List<Part> parts;
        public Content(String text) {
            this.parts = List.of(new Part(text));
        }
    }

    public static class Part {
        public String text;
        public Part(String text) { this.text = text; }
    }

    public static class GenerationConfig {
        public int maxOutputTokens = 300;
        public float temperature = 0.8f;
    }
}
