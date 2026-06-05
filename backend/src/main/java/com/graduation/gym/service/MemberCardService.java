package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.entity.MemberCard;

public interface MemberCardService extends IService<MemberCard> {
    MemberCard getByUserId(Long userId);

    boolean createCard(MemberCard memberCard);

    boolean updateCard(MemberCard memberCard);

    boolean deductBalance(Long userId, java.math.BigDecimal amount);

    boolean deductBalance(Long userId, java.math.BigDecimal amount, String businessType, Long businessId, String remark);

    boolean rechargeBalance(Long cardId, java.math.BigDecimal amount, String remark, Long operatorUserId);
}
