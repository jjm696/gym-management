package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.MemberCardTransactionResponse;
import com.graduation.gym.service.MemberCardTransactionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member-card-transactions")
public class MemberCardTransactionController {
    private final MemberCardTransactionService memberCardTransactionService;

    public MemberCardTransactionController(MemberCardTransactionService memberCardTransactionService) {
        this.memberCardTransactionService = memberCardTransactionService;
    }

    @RoleRequired({"ADMIN"})
    @GetMapping
    public ApiResponse<List<MemberCardTransactionResponse>> list(@RequestParam(required = false) Long userId) {
        return ApiResponse.ok(memberCardTransactionService.listResponses(userId));
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping("/me")
    public ApiResponse<List<MemberCardTransactionResponse>> myTransactions() {
        return ApiResponse.ok(memberCardTransactionService.listResponses(SecurityContext.get().getUserId()));
    }
}
