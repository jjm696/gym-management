package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.CourseResponse;
import com.graduation.gym.entity.Course;
import com.graduation.gym.service.CourseService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping
    public ApiResponse<List<CourseResponse>> list() {
        String role = SecurityContext.get().getRole();
        return ApiResponse.ok("ADMIN".equals(role) ? courseService.listManageableCourses() : courseService.listBookableCourses());
    }

    @RoleRequired({"ADMIN"})
    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Course course) {
        return ApiResponse.ok(courseService.saveWithScheduleCheck(course));
    }

    @RoleRequired({"ADMIN"})
    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        return ApiResponse.ok(courseService.updateWithScheduleCheck(course));
    }

    @RoleRequired({"ADMIN"})
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(courseService.deleteCourse(id));
    }

    @RoleRequired({"ADMIN"})
    @PostMapping("/{id}/status")
    public ApiResponse<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return ApiResponse.ok(courseService.updateCourseStatus(id, status));
    }
}
