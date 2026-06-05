package com.graduation.gym.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.PageResponse;
import com.graduation.gym.entity.Wiki;
import com.graduation.gym.service.WikiService;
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
@RequestMapping("/wiki")
public class WikiController {
    private final WikiService wikiService;

    public WikiController(WikiService wikiService) {
        this.wikiService = wikiService;
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping
    public ApiResponse<PageResponse<Wiki>> list(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "8") long size) {
        Page<Wiki> pageData = wikiService.page(new Page<Wiki>(page, size));
        PageResponse<Wiki> response = new PageResponse<Wiki>();
        response.setCurrent(pageData.getCurrent());
        response.setSize(pageData.getSize());
        response.setTotal(pageData.getTotal());
        response.setRecords(pageData.getRecords());
        return ApiResponse.ok(response);
    }

    @RoleRequired({"ADMIN"})
    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Wiki wiki) {
        return ApiResponse.ok(wikiService.save(wiki));
    }

    @RoleRequired({"ADMIN"})
    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Long id, @RequestBody Wiki wiki) {
        wiki.setId(id);
        return ApiResponse.ok(wikiService.updateById(wiki));
    }

    @RoleRequired({"ADMIN"})
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(wikiService.removeById(id));
    }
}
