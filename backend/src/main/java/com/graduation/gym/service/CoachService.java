package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.entity.Coach;

public interface CoachService extends IService<Coach> {
    boolean deleteCoach(Long coachId);
}
