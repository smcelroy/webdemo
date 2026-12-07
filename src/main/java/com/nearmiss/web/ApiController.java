package com.nearmiss.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.nearmiss.dto.ProgressDtos.GradeRequest;
import com.nearmiss.dto.ProgressDtos.State;
import com.nearmiss.service.ProgressService;
import com.nearmiss.service.WordService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final WordService words;
    private final ProgressService progress;

    public ApiController(WordService words, ProgressService progress) {
        this.words = words;
        this.progress = progress;
    }

    @GetMapping("/words")
    public JsonNode words() { return words.all(); }

    @GetMapping("/progress")
    public State progress() { return progress.state(); }

    @PostMapping("/grade")
    public State grade(@RequestBody GradeRequest req) {
        if (!words.exists(req.word()) || req.level() < 0 || req.level() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown word or bad level");
        }
        return progress.grade(req.word(), req.level());
    }

    @PostMapping("/reset")
    public State reset() { return progress.reset(); }
}
