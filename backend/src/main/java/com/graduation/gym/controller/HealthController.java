package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/hello")
    public ApiResponse<String> hello() {
        return ApiResponse.ok("健身房管理系统后端运行成功");
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping("/secure/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.ok("登录态有效");
    }
}
