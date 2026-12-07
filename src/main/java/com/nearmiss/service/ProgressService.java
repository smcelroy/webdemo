package com.nearmiss.service;

import com.nearmiss.dto.ProgressDtos.State;
import com.nearmiss.dto.ProgressDtos.WordStatus;
import com.nearmiss.model.StudyCounter;
import com.nearmiss.model.WordProgress;
import com.nearmiss.repo.StudyCounterRepository;
import com.nearmiss.repo.WordProgressRepository;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressService {
    /** Cards to wait before a word returns, by box. A solid word (box 3) returns after 30 cards. */
    private static final int[] GAPS = {3, 8, 16, 30};

    private final WordProgressRepository progress;
    private final StudyCounterRepository counters;

    public ProgressService(WordProgressRepository progress, StudyCounterRepository counters) {
        this.progress = progress;
        this.counters = counters;
    }

    @Transactional
    public State grade(String word, int level) {
        StudyCounter counter = counters.findById(1L).orElseGet(StudyCounter::new);
        WordProgress p = progress.findById(word).orElseGet(() -> new WordProgress(word));

        int box = p.getBox();
        if (level == 2) box = Math.min(box + 1, 3);
        else if (level == 0) box = 0;

        counter.setN(counter.getN() + 1);
        p.setBox(box);
        p.setMiss(level == 0);
        p.setDue(counter.getN() + (level == 0 ? 3 : level == 1 ? 5 : GAPS[box]));

        counters.save(counter);
        progress.save(p);
        return state();
    }

    @Transactional(readOnly = true)
    public State state() {
        int n = counters.findById(1L).map(StudyCounter::getN).orElse(0);
        Map<String, WordStatus> words = new LinkedHashMap<>();
        progress.findAll().forEach(p -> words.put(p.getWord(), new WordStatus(p.getBox(), p.getDue(), p.isMiss())));
        return new State(n, words);
    }

    @Transactional
    public State reset() {
        progress.deleteAll();
        counters.deleteAll();
        return state();
    }
}
