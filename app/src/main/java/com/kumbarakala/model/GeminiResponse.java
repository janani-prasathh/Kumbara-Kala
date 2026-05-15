package com.kumbarakala.model;

import java.util.List;

public class GeminiResponse {
    public List<Candidate> candidates;

    public String extractText() {
        if (candidates == null || candidates.isEmpty()) return "";
        Candidate c = candidates.get(0);
        if (c.content == null || c.content.parts == null || c.content.parts.isEmpty()) return "";
        return c.content.parts.get(0).text != null ? c.content.parts.get(0).text : "";
    }

    public static class Candidate {
        public Content content;
    }

    public static class Content {
        public List<Part> parts;
    }

    public static class Part {
        public String text;
    }
}
