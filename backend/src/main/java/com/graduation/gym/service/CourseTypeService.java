package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.entity.CourseType;

public interface CourseTypeService extends IService<CourseType> {
    boolean saveCourseType(CourseType courseType);

    boolean updateCourseType(CourseType courseType);

    boolean deleteCourseType(Long id);
}
