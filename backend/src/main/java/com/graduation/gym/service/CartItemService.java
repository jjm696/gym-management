package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.dto.CartItemResponse;
import com.graduation.gym.entity.CartItem;
import java.util.List;

public interface CartItemService extends IService<CartItem> {
    boolean addToCart(Long userId, Long goodsId, Integer quantity);

    List<CartItemResponse> listByUserId(Long userId);

    boolean removeByUserAndGoods(Long userId, Long goodsId);

    boolean clearByUserId(Long userId);
}
