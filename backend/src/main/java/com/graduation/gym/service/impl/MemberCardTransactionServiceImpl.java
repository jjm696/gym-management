package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.dto.MemberCardTransactionResponse;
import com.graduation.gym.entity.MemberCard;
import com.graduation.gym.entity.MemberCardTransaction;
import com.graduation.gym.entity.User;
import com.graduation.gym.mapper.MemberCardMapper;
import com.graduation.gym.mapper.MemberCardTransactionMapper;
import com.graduation.gym.mapper.UserMapper;
import com.graduation.gym.service.MemberCardTransactionService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class MemberCardTransactionServiceImpl extends ServiceImpl<MemberCardTransactionMapper, MemberCardTransaction> implements MemberCardTransactionService {
    private final MemberCardMapper memberCardMapper;
    private final UserMapper userMapper;

    public MemberCardTransactionServiceImpl(MemberCardMapper memberCardMapper, UserMapper userMapper) {
        this.memberCardMapper = memberCardMapper;
        this.userMapper = userMapper;
    }

    @Override
    public void recordTransaction(Long cardId,
                                  Long userId,
                                  String transactionType,
                                  String businessType,
                                  Long businessId,
                                  BigDecimal amount,
                                  BigDecimal balanceBefore,
                                  BigDecimal balanceAfter,
                                  String remark,
                                  Long operatorUserId) {
        MemberCardTransaction record = new MemberCardTransaction();
        record.setCardId(cardId);
        record.setUserId(userId);
        record.setTransactionType(transactionType);
        record.setBusinessType(businessType);
        record.setBusinessId(businessId);
        record.setAmount(amount);
        record.setBalanceBefore(balanceBefore);
        record.setBalanceAfter(balanceAfter);
        record.setRemark(remark);
        record.setOperatorUserId(operatorUserId);
        record.setCreatedAt(LocalDateTime.now());
        save(record);
    }

    @Override
    public List<MemberCardTransactionResponse> listResponses(Long userId) {
        Map<Long, User> userMap = new HashMap<Long, User>();
        for (User user : userMapper.selectList(null)) {
            userMap.put(user.getId(), user);
        }
        Map<Long, MemberCard> cardMap = new HashMap<Long, MemberCard>();
        for (MemberCard card : memberCardMapper.selectList(null)) {
            cardMap.put(card.getId(), card);
        }

        LambdaQueryWrapper<MemberCardTransaction> wrapper = new LambdaQueryWrapper<MemberCardTransaction>()
                .orderByDesc(MemberCardTransaction::getCreatedAt);
        if (userId != null) {
            wrapper.eq(MemberCardTransaction::getUserId, userId);
        }

        List<MemberCardTransactionResponse> result = new ArrayList<MemberCardTransactionResponse>();
        for (MemberCardTransaction item : list(wrapper)) {
            MemberCardTransactionResponse row = new MemberCardTransactionResponse();
            row.setId(item.getId());
            row.setCardId(item.getCardId());
            row.setUserId(item.getUserId());
            row.setTransactionType(item.getTransactionType());
            row.setBusinessType(item.getBusinessType());
            row.setBusinessId(item.getBusinessId());
            row.setAmount(item.getAmount());
            row.setBalanceBefore(item.getBalanceBefore());
            row.setBalanceAfter(item.getBalanceAfter());
            row.setRemark(item.getRemark());
            row.setOperatorUserId(item.getOperatorUserId());
            row.setCreatedAt(item.getCreatedAt());

            User targetUser = userMap.get(item.getUserId());
            row.setUsername(targetUser == null ? "-" : targetUser.getUsername());
            User operator = userMap.get(item.getOperatorUserId());
            row.setOperatorName(operator == null ? "-" : operator.getUsername());
            MemberCard card = cardMap.get(item.getCardId());
            row.setCardNo(card == null ? "-" : card.getCardNo());
            result.add(row);
        }
        return result;
    }
}
