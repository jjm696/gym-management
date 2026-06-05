package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);

    boolean createUser(User user);

    boolean updateUser(User user);

    boolean deleteUser(Long userId);

    boolean verifyPasswordAndUpgradeIfNeeded(User user, String rawPassword);
}
