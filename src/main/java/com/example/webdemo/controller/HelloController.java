package com.example.webdemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class HelloController {

    private final RestClient restClient = RestClient.create();

    public String getWord(String version, String word) {
        return restClient
                .get()
                .uri("https://api.dictionaryapi.dev/api/{version}/entries/en/{word}", version, word)
                .retrieve()
                .body(String.class);
    }
    @GetMapping("/dictionary/{word}")
    public String index(@PathVariable String word) {
        return getWord("v2", word);
    }

}