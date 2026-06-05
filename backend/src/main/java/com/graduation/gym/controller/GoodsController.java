package com.graduation.gym.controller;

import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.GoodsResponse;
import com.graduation.gym.entity.Goods;
import com.graduation.gym.service.GoodsService;
import java.util.List;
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
@RequestMapping("/goods")
public class GoodsController {
    private final GoodsService goodsService;

    public GoodsController(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @RoleRequired({"ADMIN", "MEMBER"})
    @GetMapping
    public ApiResponse<List<GoodsResponse>> list() {
        String role = SecurityContext.get().getRole();
        return ApiResponse.ok("ADMIN".equals(role) ? goodsService.listManageableGoods() : goodsService.listAvailableGoods());
    }

    @RoleRequired({"ADMIN"})
    @PostMapping
    public ApiResponse<Boolean> create(@RequestBody Goods goods) {
        return ApiResponse.ok(goodsService.saveGoods(goods));
    }

    @RoleRequired({"ADMIN"})
    @PutMapping("/{id}")
    public ApiResponse<Boolean> update(@PathVariable Long id, @RequestBody Goods goods) {
        goods.setId(id);
        return ApiResponse.ok(goodsService.updateGoods(goods));
    }

    @RoleRequired({"ADMIN"})
    @PostMapping("/{id}/deduct-stock")
    public ApiResponse<Boolean> deductStock(@PathVariable Long id, @RequestParam Integer quantity) {
        return ApiResponse.ok(goodsService.deductStock(id, quantity));
    }

    @RoleRequired({"ADMIN"})
    @DeleteMapping("/{id}")
    public ApiResponse<Boolean> delete(@PathVariable Long id) {
        return ApiResponse.ok(goodsService.deleteGoods(id));
    }
}
