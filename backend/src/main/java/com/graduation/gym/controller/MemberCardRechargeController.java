package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.RechargeRequest;
import com.graduation.gym.service.MemberCardService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member-cards")
public class MemberCardRechargeController {
    private final MemberCardService memberCardService;

    public MemberCardRechargeController(MemberCardService memberCardService) {
        this.memberCardService = memberCardService;
    }

    @RoleRequired({"ADMIN"})
    @PostMapping("/{id}/recharge")
    public ApiResponse<Boolean> recharge(@PathVariable Long id, @RequestBody RechargeRequest request) {
        return ApiResponse.ok(memberCardService.rechargeBalance(
                id,
                request.getAmount(),
                request.getRemark(),
                SecurityContext.get().getUserId()
        ));
    }
}
