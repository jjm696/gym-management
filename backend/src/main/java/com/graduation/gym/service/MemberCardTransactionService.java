package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.dto.MemberCardTransactionResponse;
import com.graduation.gym.entity.MemberCardTransaction;
import java.math.BigDecimal;
import java.util.List;

public interface MemberCardTransactionService extends IService<MemberCardTransaction> {
    void recordTransaction(Long cardId,
                           Long userId,
                           String transactionType,
                           String businessType,
                           Long businessId,
                           BigDecimal amount,
                           BigDecimal balanceBefore,
                           BigDecimal balanceAfter,
                           String remark,
                           Long operatorUserId);

    List<MemberCardTransactionResponse> listResponses(Long userId);
}
