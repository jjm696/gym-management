package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.entity.MemberCard;
import com.graduation.gym.mapper.MemberCardMapper;
import com.graduation.gym.service.MemberCardService;
import com.graduation.gym.service.MemberCardTransactionService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MemberCardServiceImpl extends ServiceImpl<MemberCardMapper, MemberCard> implements MemberCardService {
    private final MemberCardTransactionService memberCardTransactionService;

    public MemberCardServiceImpl(MemberCardTransactionService memberCardTransactionService) {
        this.memberCardTransactionService = memberCardTransactionService;
    }

    @Override
    public MemberCard getByUserId(Long userId) {
        return getOne(new LambdaQueryWrapper<MemberCard>().eq(MemberCard::getUserId, userId).last("limit 1"));
    }

    @Override
    public boolean createCard(MemberCard memberCard) {
        if (memberCard.getUserId() == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        if (!StringUtils.hasText(memberCard.getCardType())) {
            throw new IllegalArgumentException("卡种不能为空");
        }
        if (!StringUtils.hasText(memberCard.getCardNo())) {
            memberCard.setCardNo(generateCardNo());
        }
        if (memberCard.getBalance() == null) {
            memberCard.setBalance(BigDecimal.ZERO);
        }
        if (!StringUtils.hasText(memberCard.getStatus())) {
            memberCard.setStatus("ACTIVE");
        }
        if (memberCard.getExpireDate() == null) {
            memberCard.setExpireDate(calculateExpireDate(memberCard.getCardType()));
        }
        return save(memberCard);
    }

    @Override
    public boolean updateCard(MemberCard memberCard) {
        MemberCard existing = getById(memberCard.getId());
        if (existing == null) {
            throw new IllegalArgumentException("会员卡不存在");
        }
        if (!StringUtils.hasText(memberCard.getCardNo())) {
            memberCard.setCardNo(existing.getCardNo());
        }
        if (!StringUtils.hasText(memberCard.getStatus())) {
            memberCard.setStatus(existing.getStatus());
        }
        if (memberCard.getExpireDate() == null) {
            memberCard.setExpireDate(existing.getExpireDate());
        }
        return updateById(memberCard);
    }

    @Override
    public boolean deductBalance(Long userId, BigDecimal amount) {
        return deductBalance(userId, amount, "UNKNOWN", null, "余额扣减");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductBalance(Long userId, BigDecimal amount, String businessType, Long businessId, String remark) {
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("用户和扣费金额不能为空");
        }
        MemberCard card = getByUserId(userId);
        if (card == null) {
            throw new IllegalArgumentException("当前用户没有会员卡");
        }
        if (!"ACTIVE".equals(card.getStatus())) {
            throw new IllegalArgumentException("会员卡当前不可用");
        }
        if (card.getBalance() == null || card.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("会员卡余额不足");
        }
        BigDecimal before = card.getBalance();
        BigDecimal after = before.subtract(amount);
        card.setBalance(after);
        boolean updated = updateById(card);
        if (updated) {
            memberCardTransactionService.recordTransaction(
                    card.getId(),
                    userId,
                    "CONSUME",
                    businessType,
                    businessId,
                    amount,
                    before,
                    after,
                    remark,
                    userId
            );
        }
        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean rechargeBalance(Long cardId, BigDecimal amount, String remark, Long operatorUserId) {
        if (cardId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("充值会员卡和金额不能为空");
        }
        MemberCard card = getById(cardId);
        if (card == null) {
            throw new IllegalArgumentException("会员卡不存在");
        }
        BigDecimal before = card.getBalance() == null ? BigDecimal.ZERO : card.getBalance();
        BigDecimal after = before.add(amount);
        card.setBalance(after);
        boolean updated = updateById(card);
        if (updated) {
            memberCardTransactionService.recordTransaction(
                    card.getId(),
                    card.getUserId(),
                    "RECHARGE",
                    "MANUAL_RECHARGE",
                    null,
                    amount,
                    before,
                    after,
                    remark,
                    operatorUserId
            );
        }
        return updated;
    }

    private String generateCardNo() {
        int maxNumber = 20260000;
        for (MemberCard item : list()) {
            String cardNo = item.getCardNo();
            if (!StringUtils.hasText(cardNo) || !cardNo.startsWith("CARD")) {
                continue;
            }
            try {
                int number = Integer.parseInt(cardNo.substring(4));
                if (number > maxNumber) {
                    maxNumber = number;
                }
            } catch (NumberFormatException ignore) {
                // Skip malformed historical card numbers.
            }
        }
        return "CARD" + (maxNumber + 1);
    }

    private LocalDate calculateExpireDate(String cardType) {
        LocalDate now = LocalDate.now();
        if ("月卡".equals(cardType)) {
            return now.plusMonths(1);
        }
        if ("季卡".equals(cardType)) {
            return now.plusMonths(3);
        }
        return now.plusYears(1);
    }
}
