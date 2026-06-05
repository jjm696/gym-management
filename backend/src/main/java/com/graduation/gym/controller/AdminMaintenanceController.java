package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.entity.User;
import com.graduation.gym.service.UserService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/maintenance")
@RoleRequired({"ADMIN"})
public class AdminMaintenanceController {
    private final UserService userService;

    public AdminMaintenanceController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/migrate-passwords")
    public ApiResponse<Map<String, Integer>> migratePasswords() {
        List<User> users = userService.list();
        int upgraded = 0;
        for (User user : users) {
            if (userService.verifyPasswordAndUpgradeIfNeeded(user, user.getPassword())) {
                upgraded++;
            }
        }
        Map<String, Integer> result = new HashMap<String, Integer>();
        result.put("total", users.size());
        result.put("upgraded", upgraded);
        return ApiResponse.ok(result);
    }
}
