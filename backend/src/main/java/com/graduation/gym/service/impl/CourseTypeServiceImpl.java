package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.entity.Course;
import com.graduation.gym.entity.CourseType;
import com.graduation.gym.mapper.CourseTypeMapper;
import com.graduation.gym.service.CourseService;
import com.graduation.gym.service.CourseTypeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CourseTypeServiceImpl extends ServiceImpl<CourseTypeMapper, CourseType> implements CourseTypeService {
    private final CourseService courseService;

    public CourseTypeServiceImpl(CourseService courseService) {
        this.courseService = courseService;
    }

    @Override
    public boolean saveCourseType(CourseType courseType) {
        validateName(courseType);
        return save(courseType);
    }

    @Override
    public boolean updateCourseType(CourseType courseType) {
        validateName(courseType);
        return updateById(courseType);
    }

    @Override
    public boolean deleteCourseType(Long id) {
        CourseType courseType = getById(id);
        if (courseType == null) {
            throw new IllegalArgumentException("课程类型不存在");
        }
        boolean inUse = courseService.count(new LambdaQueryWrapper<Course>()
                .eq(Course::getType, courseType.getName())) > 0;
        if (inUse) {
            throw new IllegalArgumentException("该课程类型已被课程使用，不能删除");
        }
        return removeById(id);
    }

    private void validateName(CourseType courseType) {
        if (courseType == null || !StringUtils.hasText(courseType.getName())) {
            throw new IllegalArgumentException("课程类型名称不能为空");
        }
        LambdaQueryWrapper<CourseType> wrapper = new LambdaQueryWrapper<CourseType>()
                .eq(CourseType::getName, courseType.getName());
        if (courseType.getId() != null) {
            wrapper.ne(CourseType::getId, courseType.getId());
        }
        if (count(wrapper) > 0) {
            throw new IllegalArgumentException("课程类型名称已存在");
        }
    }
}
