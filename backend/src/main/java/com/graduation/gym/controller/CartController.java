package com.graduation.gym.controller;

import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.CartItemResponse;
import com.graduation.gym.entity.Goods;
import com.graduation.gym.entity.GoodsOrder;
import com.graduation.gym.service.CartItemService;
import com.graduation.gym.service.GoodsOrderService;
import com.graduation.gym.service.GoodsService;
import com.graduation.gym.service.MemberCardService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
@RoleRequired({"MEMBER"})
public class CartController {
    private final CartItemService cartItemService;
    private final GoodsService goodsService;
    private final GoodsOrderService goodsOrderService;
    private final MemberCardService memberCardService;

    public CartController(CartItemService cartItemService,
                          GoodsService goodsService,
                          GoodsOrderService goodsOrderService,
                          MemberCardService memberCardService) {
        this.cartItemService = cartItemService;
        this.goodsService = goodsService;
        this.goodsOrderService = goodsOrderService;
        this.memberCardService = memberCardService;
    }

    @PostMapping("/items")
    public ApiResponse<Boolean> addItem(@RequestParam Long goodsId, @RequestParam Integer quantity) {
        return ApiResponse.ok(cartItemService.addToCart(SecurityContext.get().getUserId(), goodsId, quantity));
    }

    @GetMapping("/items")
    public ApiResponse<List<CartItemResponse>> listItems() {
        return ApiResponse.ok(cartItemService.listByUserId(SecurityContext.get().getUserId()));
    }

    @DeleteMapping("/items/{goodsId}")
    public ApiResponse<Boolean> removeItem(@PathVariable Long goodsId) {
        return ApiResponse.ok(cartItemService.removeByUserAndGoods(SecurityContext.get().getUserId(), goodsId));
    }

    @PostMapping("/checkout")
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<Map<String, Object>> checkout() {
        Long userId = SecurityContext.get().getUserId();
        List<CartItemResponse> items = cartItemService.listByUserId(userId);
        if (items.isEmpty()) {
            throw new IllegalArgumentException("购物车为空");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (CartItemResponse item : items) {
            BigDecimal amount = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            total = total.add(amount);
        }
        memberCardService.deductBalance(userId, total, "CART_CHECKOUT", null, "购物车结算，共 " + items.size() + " 项");
        for (CartItemResponse item : items) {
            goodsService.deductStock(item.getGoodsId(), item.getQuantity());
            GoodsOrder order = new GoodsOrder();
            order.setUserId(userId);
            order.setGoodsId(item.getGoodsId());
            order.setQuantity(item.getQuantity());
            order.setAmount(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
            order.setCreatedAt(LocalDateTime.now());
            goodsOrderService.save(order);
        }
        cartItemService.clearByUserId(userId);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("totalAmount", total);
        result.put("message", "购物车结算成功");
        return ApiResponse.ok(result);
    }
}
