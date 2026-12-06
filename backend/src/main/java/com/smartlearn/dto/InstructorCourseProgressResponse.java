package com.smartlearn.dto;

import com.smartlearn.entity.Enrollment;

public record InstructorCourseProgressResponse(
        Long studentId,
        String studentName,
        String studentEmail,
        long completedLessons,
        long totalLessons,
        int percentage
) {
    public static InstructorCourseProgressResponse from(
            Enrollment enrollment,
            long completedLessons,
            long totalLessons) {
        int percentage = totalLessons == 0
                ? 0
                : (int) Math.round((completedLessons * 100.0) / totalLessons);
        return new InstructorCourseProgressResponse(
                enrollment.getStudent().getId(),
                enrollment.getStudent().getName(),
                enrollment.getStudent().getEmail(),
                completedLessons,
                totalLessons,
                percentage);
    }
}
