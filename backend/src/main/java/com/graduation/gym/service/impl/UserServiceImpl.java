package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.auth.SecurityUser;
import com.graduation.gym.entity.CourseBooking;
import com.graduation.gym.entity.GoodsOrder;
import com.graduation.gym.entity.MemberCard;
import com.graduation.gym.entity.User;
import com.graduation.gym.mapper.UserMapper;
import com.graduation.gym.service.CartItemService;
import com.graduation.gym.service.CourseBookingService;
import com.graduation.gym.service.GoodsOrderService;
import com.graduation.gym.service.MemberCardService;
import com.graduation.gym.service.UserService;
import com.graduation.gym.util.PasswordUtil;
import java.util.HashSet;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final PasswordUtil passwordUtil;
    private final MemberCardService memberCardService;
    private final CourseBookingService courseBookingService;
    private final GoodsOrderService goodsOrderService;
    private final CartItemService cartItemService;

    public UserServiceImpl(PasswordUtil passwordUtil,
                           MemberCardService memberCardService,
                           CourseBookingService courseBookingService,
                           GoodsOrderService goodsOrderService,
                           CartItemService cartItemService) {
        this.passwordUtil = passwordUtil;
        this.memberCardService = memberCardService;
        this.courseBookingService = courseBookingService;
        this.goodsOrderService = goodsOrderService;
        this.cartItemService = cartItemService;
    }

    @Override
    public User findByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username).last("limit 1"));
    }

    @Override
    public boolean createUser(User user) {
        validateUser(user, true);
        if (user.getId() == null) {
            user.setId(generateNextUserId());
        }
        user.setPassword(passwordUtil.encode(user.getPassword()));
        return save(user);
    }

    @Override
    public boolean updateUser(User user) {
        validateUser(user, false);
        User existing = getById(user.getId());
        if (existing == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (!StringUtils.hasText(user.getPassword())) {
            user.setPassword(existing.getPassword());
        } else {
            user.setPassword(passwordUtil.encode(user.getPassword()));
        }
        return updateById(user);
    }

    @Override
    public boolean deleteUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        User existing = getById(userId);
        if (existing == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if ("ADMIN".equals(existing.getRole())) {
            throw new IllegalArgumentException("管理员账号不允许删除");
        }
        SecurityUser operator = SecurityContext.get();
        if (operator != null && userId.equals(operator.getUserId())) {
            throw new IllegalArgumentException("当前登录账号不能删除");
        }
        memberCardService.remove(new LambdaQueryWrapper<MemberCard>().eq(MemberCard::getUserId, userId));
        courseBookingService.remove(new LambdaQueryWrapper<CourseBooking>().eq(CourseBooking::getUserId, userId));
        goodsOrderService.remove(new LambdaQueryWrapper<GoodsOrder>().eq(GoodsOrder::getUserId, userId));
        cartItemService.clearByUserId(userId);
        return removeById(userId);
    }

    @Override
    public boolean verifyPasswordAndUpgradeIfNeeded(User user, String rawPassword) {
        boolean matched = passwordUtil.matches(rawPassword, user.getPassword());
        if (matched && passwordUtil.needsUpgrade(user.getPassword())) {
            User update = new User();
            update.setId(user.getId());
            update.setPassword(passwordUtil.encode(rawPassword));
            updateById(update);
        }
        return matched;
    }

    private void validateUser(User user, boolean create) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (create && !StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (!StringUtils.hasText(user.getRole())) {
            throw new IllegalArgumentException("角色不能为空");
        }
    }

    private Long generateNextUserId() {
        Set<Long> usedIds = new HashSet<Long>();
        for (User item : list()) {
            if (item.getId() != null && item.getId() > 0) {
                usedIds.add(item.getId());
            }
        }
        long candidate = 1L;
        while (usedIds.contains(candidate)) {
            candidate++;
        }
        return candidate;
    }
}
