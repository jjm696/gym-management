package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.dto.CartItemResponse;
import com.graduation.gym.entity.CartItem;
import com.graduation.gym.entity.Goods;
import com.graduation.gym.mapper.CartItemMapper;
import com.graduation.gym.service.CartItemService;
import com.graduation.gym.service.GoodsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CartItemServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartItemService {
    private final GoodsService goodsService;

    public CartItemServiceImpl(GoodsService goodsService) {
        this.goodsService = goodsService;
    }

    @Override
    public boolean addToCart(Long userId, Long goodsId, Integer quantity) {
        if (userId == null || goodsId == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("购物车参数不合法");
        }
        CartItem existing = getOne(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getGoodsId, goodsId)
                .last("limit 1"));
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            return updateById(existing);
        }
        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setGoodsId(goodsId);
        item.setQuantity(quantity);
        item.setCreatedAt(java.time.LocalDateTime.now());
        return save(item);
    }

    @Override
    public List<CartItemResponse> listByUserId(Long userId) {
        List<CartItemResponse> result = new ArrayList<CartItemResponse>();
        for (CartItem item : list(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId))) {
            Goods goods = goodsService.getById(item.getGoodsId());
            CartItemResponse response = new CartItemResponse();
            response.setId(item.getId());
            response.setGoodsId(item.getGoodsId());
            response.setGoodsName(goods == null ? "-" : goods.getName());
            response.setPrice(goods == null ? java.math.BigDecimal.ZERO : goods.getPrice());
            response.setQuantity(item.getQuantity());
            if (goods != null && goods.getImagePaths() != null && !goods.getImagePaths().trim().isEmpty()) {
                response.setImageList(Arrays.asList(goods.getImagePaths().split(",")));
            }
            result.add(response);
        }
        return result;
    }

    @Override
    public boolean removeByUserAndGoods(Long userId, Long goodsId) {
        return remove(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getGoodsId, goodsId));
    }

    @Override
    public boolean clearByUserId(Long userId) {
        return remove(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
    }
}
