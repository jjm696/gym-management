package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.dto.GoodsResponse;
import com.graduation.gym.entity.Goods;
import java.util.List;

public interface GoodsService extends IService<Goods> {
    boolean saveGoods(Goods goods);

    boolean updateGoods(Goods goods);

    List<GoodsResponse> listManageableGoods();

    List<GoodsResponse> listAvailableGoods();

    boolean deductStock(Long goodsId, Integer quantity);

    boolean deleteGoods(Long goodsId);
}
