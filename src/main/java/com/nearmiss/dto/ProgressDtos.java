package com.nearmiss.dto;

import java.util.Map;

public final class ProgressDtos {
    private ProgressDtos() {}

    public record WordStatus(int box, int due, boolean miss) {}

    public record State(int n, Map<String, WordStatus> words) {}

    /** level: 2 = right first try, 1 = right after a wrong try, 0 = gave up. */
    public record GradeRequest(String word, int level) {}
}
