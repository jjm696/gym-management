package com.graduation.gym.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.gym.dto.CourseResponse;
import com.graduation.gym.entity.Course;
import java.util.List;

public interface CourseService extends IService<Course> {
    boolean saveWithScheduleCheck(Course course);

    boolean updateWithScheduleCheck(Course course);

    boolean deleteCourse(Long courseId);

    boolean updateCourseStatus(Long courseId, String status);

    List<CourseResponse> listManageableCourses();

    List<CourseResponse> listBookableCourses();

    List<CourseResponse> listWithCoachName();
}
