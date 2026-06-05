package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.entity.MemberCard;
import com.graduation.gym.service.MemberCardService;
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
@RequestMapping("/member-cards")
public class MemberCardController {
    private final MemberCardService memberCardService;

    public MemberCardController(MemberCardService memberCardService) {
        this.memberCardService = memberCardService;
    }

    @RoleRequired({"ADMIN"})
    @GetMapping
    public ApiResponse<List<MemberCard>> list() {
        return ApiResponse.ok(memberCardService.list());
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping("/me")
    public ApiResponse<MemberCard> myCard() {
        return ApiResponse.ok(memberCardService.getByUserId(SecurityContext.get().getUserId()));
    }

    @RoleRequired({"ADMIN"})
    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody MemberCard memberCard) {
        return ApiResponse.ok(memberCardService.createCard(memberCard));
    }

    @RoleRequired({"ADMIN"})
    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Long id, @RequestBody MemberCard memberCard) {
        memberCard.setId(id);
        return ApiResponse.ok(memberCardService.updateCard(memberCard));
    }

    @RoleRequired({"ADMIN"})
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(memberCardService.removeById(id));
    }
}
