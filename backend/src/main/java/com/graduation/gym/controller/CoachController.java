package com.graduation.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.PageResponse;
import com.graduation.gym.entity.Coach;
import com.graduation.gym.service.CoachService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/coaches")
public class CoachController {
    private final CoachService coachService;

    public CoachController(CoachService coachService) {
        this.coachService = coachService;
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping
    public ApiResponse<PageResponse<Coach>> list(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "8") long size) {
        Page<Coach> pageData = coachService.page(new Page<Coach>(page, size));
        PageResponse<Coach> response = new PageResponse<Coach>();
        response.setCurrent(pageData.getCurrent());
        response.setSize(pageData.getSize());
        response.setTotal(pageData.getTotal());
        response.setRecords(pageData.getRecords());
        return ApiResponse.ok(response);
    }

    @RoleRequired({"ADMIN"})
    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Coach coach) {
        return ApiResponse.ok(coachService.save(coach));
    }

    @RoleRequired({"ADMIN"})
    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Long id, @RequestBody Coach coach) {
        coach.setId(id);
        return ApiResponse.ok(coachService.updateById(coach));
    }

    @RoleRequired({"ADMIN"})
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(coachService.deleteCoach(id));
    }
}
