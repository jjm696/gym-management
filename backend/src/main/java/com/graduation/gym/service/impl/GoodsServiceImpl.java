package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.entity.CartItem;
import com.graduation.gym.dto.GoodsResponse;
import com.graduation.gym.entity.Goods;
import com.graduation.gym.entity.GoodsOrder;
import com.graduation.gym.mapper.CartItemMapper;
import com.graduation.gym.mapper.GoodsMapper;
import com.graduation.gym.mapper.GoodsOrderMapper;
import com.graduation.gym.service.GoodsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {
    private final GoodsOrderMapper goodsOrderMapper;
    private final CartItemMapper cartItemMapper;

    public GoodsServiceImpl(GoodsOrderMapper goodsOrderMapper, CartItemMapper cartItemMapper) {
        this.goodsOrderMapper = goodsOrderMapper;
        this.cartItemMapper = cartItemMapper;
    }

    @Override
    public boolean saveGoods(Goods goods) {
        fillDefaults(goods);
        return save(goods);
    }

    @Override
    public boolean updateGoods(Goods goods) {
        fillDefaults(goods);
        return updateById(goods);
    }

    @Override
    public List<GoodsResponse> listManageableGoods() {
        return buildResponses(list());
    }

    @Override
    public List<GoodsResponse> listAvailableGoods() {
        // Members should only browse goods that are still on shelf.
        return buildResponses(list(new LambdaQueryWrapper<Goods>()
                .and((wrapper) -> wrapper.ne(Goods::getStatus, "OFF_SHELF").or().isNull(Goods::getStatus))));
    }

    @Override
    public boolean deductStock(Long goodsId, Integer quantity) {
        if (goodsId == null || quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("商品和扣减数量不能为空");
        }
        Goods goods = getById(goodsId);
        if (goods == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        if ("OFF_SHELF".equals(goods.getStatus())) {
            throw new IllegalArgumentException("商品已下架");
        }
        if (goods.getStock() == null || goods.getStock() < quantity) {
            throw new IllegalArgumentException("商品库存不足");
        }
        // Inventory is updated immediately after validation so later order/cart
        // flows can trust the remaining stock value.
        goods.setStock(goods.getStock() - quantity);
        return updateById(goods);
    }

    @Override
    public boolean deleteGoods(Long goodsId) {
        if (goodsId == null) {
            throw new IllegalArgumentException("商品ID不能为空");
        }
        Goods goods = getById(goodsId);
        if (goods == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        long orderCount = goodsOrderMapper.selectCount(new LambdaQueryWrapper<GoodsOrder>()
                .eq(GoodsOrder::getGoodsId, goodsId));
        if (orderCount > 0) {
            throw new IllegalArgumentException("该商品已有购买记录，不能删除");
        }
        long cartCount = cartItemMapper.selectCount(new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getGoodsId, goodsId));
        if (cartCount > 0) {
            throw new IllegalArgumentException("该商品仍在购物车中，不能删除");
        }
        return removeById(goodsId);
    }

    private List<GoodsResponse> buildResponses(List<Goods> goodsList) {
        List<GoodsResponse> records = new ArrayList<GoodsResponse>();
        for (Goods item : goodsList) {
            GoodsResponse row = new GoodsResponse();
            row.setId(item.getId());
            row.setName(item.getName());
            row.setPrice(item.getPrice());
            row.setStock(item.getStock());
            row.setImagePath(item.getImagePath());
            row.setDescription(item.getDescription());
            row.setStatus(item.getStatus());
            if (item.getImagePaths() != null && !item.getImagePaths().trim().isEmpty()) {
                row.setImageList(Arrays.asList(item.getImagePaths().split(",")));
            }
            records.add(row);
        }
        return records;
    }

    private void fillDefaults(Goods goods) {
        if (!StringUtils.hasText(goods.getStatus())) {
            goods.setStatus("ACTIVE");
        }
    }
}
