package com.smartlearn.controller;

import com.smartlearn.dto.ApiResponse;
import com.smartlearn.dto.StudentDashboardResponse;
import com.smartlearn.service.StudentDashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class StudentDashboardController {

    private final StudentDashboardService studentDashboardService;

    public StudentDashboardController(StudentDashboardService studentDashboardService) {
        this.studentDashboardService = studentDashboardService;
    }

    @GetMapping("/student")
    public ApiResponse<StudentDashboardResponse> getStudentDashboard(Authentication authentication) {
        return ApiResponse.success(
                "Student dashboard retrieved successfully",
                studentDashboardService.getDashboard(authentication.getName()));
    }
}
