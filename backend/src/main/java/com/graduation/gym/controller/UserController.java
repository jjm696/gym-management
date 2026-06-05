package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.auth.SecurityUser;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.UserProfileResponse;
import com.graduation.gym.dto.UserResponse;
import com.graduation.gym.entity.User;
import com.graduation.gym.service.MemberCardService;
import com.graduation.gym.service.UserService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final MemberCardService memberCardService;

    public UserController(UserService userService, MemberCardService memberCardService) {
        this.userService = userService;
        this.memberCardService = memberCardService;
    }

    @RoleRequired({"ADMIN"})
    @GetMapping
    public ApiResponse<List<UserResponse>> list() {
        List<UserResponse> result = new ArrayList<UserResponse>();
        for (User user : userService.list()) {
            UserResponse item = new UserResponse();
            item.setId(user.getId());
            item.setUsername(user.getUsername());
            item.setRealName(user.getRealName());
            item.setPhone(user.getPhone());
            item.setAvatarUrl(user.getAvatarUrl());
            item.setRole(user.getRole());
            item.setCreatedAt(user.getCreatedAt());
            result.add(item);
        }
        return ApiResponse.ok(result);
    }

    @RoleRequired({"ADMIN"})
    @GetMapping("/{id}")
    public ApiResponse<User> detail(@PathVariable Long id) {
        return ApiResponse.ok(userService.getById(id));
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me() {
        SecurityUser securityUser = SecurityContext.get();
        User user = userService.getById(securityUser.getUserId());
        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setPhone(user.getPhone());
        response.setAvatarUrl(user.getAvatarUrl());
        response.setRole(user.getRole());
        response.setMemberCard(memberCardService.getByUserId(user.getId()));
        return ApiResponse.ok(response);
    }

    @RoleRequired({"ADMIN"})
    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody User user) {
        return ApiResponse.ok(userService.createUser(user));
    }

    @RoleRequired({"ADMIN"})
    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        return ApiResponse.ok(userService.updateUser(user));
    }

    @RoleRequired({"ADMIN"})
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(userService.deleteUser(id));
    }
}
