package com.smartlearn.dto;

import java.util.List;

public record CourseProgressResponse(
        Long courseId,
        long completedLessons,
        long totalLessons,
        int percentage,
        List<Long> completedLessonIds
) {
}
