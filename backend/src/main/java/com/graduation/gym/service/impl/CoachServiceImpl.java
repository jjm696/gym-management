package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.entity.Coach;
import com.graduation.gym.entity.Course;
import com.graduation.gym.mapper.CoachMapper;
import com.graduation.gym.mapper.CourseMapper;
import com.graduation.gym.service.CoachService;
import org.springframework.stereotype.Service;

@Service
public class CoachServiceImpl extends ServiceImpl<CoachMapper, Coach> implements CoachService {
    private final CourseMapper courseMapper;

    public CoachServiceImpl(CourseMapper courseMapper) {
        this.courseMapper = courseMapper;
    }

    @Override
    public boolean deleteCoach(Long coachId) {
        if (coachId == null) {
            throw new IllegalArgumentException("教练ID不能为空");
        }
        Coach coach = getById(coachId);
        if (coach == null) {
            throw new IllegalArgumentException("教练不存在");
        }
        long courseCount = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getCoachId, coachId));
        if (courseCount > 0) {
            throw new IllegalArgumentException("该教练已有课程安排，不能删除");
        }
        return removeById(coachId);
    }
}
