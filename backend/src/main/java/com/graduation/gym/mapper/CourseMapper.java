package com.graduation.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.gym.entity.Course;
import org.apache.ibatis.annotations.Update;

public interface CourseMapper extends BaseMapper<Course> {
    @Update("SET FOREIGN_KEY_CHECKS = 0")
    void disableForeignKeyChecks();

    @Update("SET FOREIGN_KEY_CHECKS = 1")
    void enableForeignKeyChecks();
}
