package com.nearmiss.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

/** Serves the word list from src/main/resources/words.json. Add words there; no frontend change needed. */
@Service
public class WordService {
    private final JsonNode words;

    public WordService(ObjectMapper mapper) throws IOException {
        try (InputStream in = new ClassPathResource("words.json").getInputStream()) {
            this.words = mapper.readTree(in);
        }
    }

    public JsonNode all() { return words; }

    public boolean exists(String word) {
        for (JsonNode n : words) {
            if (n.get("word").asText().equals(word)) return true;
        }
        return false;
    }
}
