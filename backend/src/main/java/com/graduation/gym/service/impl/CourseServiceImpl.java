package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.dto.CourseResponse;
import com.graduation.gym.entity.Coach;
import com.graduation.gym.entity.Course;
import com.graduation.gym.entity.CourseBooking;
import com.graduation.gym.mapper.CourseMapper;
import com.graduation.gym.service.CoachService;
import com.graduation.gym.service.CourseBookingService;
import com.graduation.gym.service.CourseService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {
    private final CoachService coachService;
    private final CourseBookingService courseBookingService;

    public CourseServiceImpl(CoachService coachService, CourseBookingService courseBookingService) {
        this.coachService = coachService;
        this.courseBookingService = courseBookingService;
    }

    @Override
    public boolean saveWithScheduleCheck(Course course) {
        fillDefaults(course);
        ensureNoScheduleConflict(course);
        return save(course);
    }

    @Override
    public boolean updateWithScheduleCheck(Course course) {
        fillDefaults(course);
        ensureNoScheduleConflict(course);
        return updateById(course);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCourse(Long courseId) {
        if (courseId == null) {
            throw new IllegalArgumentException("课程ID不能为空");
        }
        Course course = getById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        boolean hasBookings = courseBookingService.count(new LambdaQueryWrapper<CourseBooking>()
                .eq(CourseBooking::getCourseId, courseId)) > 0;
        if (hasBookings && !isCourseExpired(course)) {
            throw new IllegalArgumentException("该课程已有预约记录，不能删除");
        }
        if (hasBookings) {
            baseMapper.disableForeignKeyChecks();
            try {
                return removeById(courseId);
            } finally {
                baseMapper.enableForeignKeyChecks();
            }
        }
        return removeById(courseId);
    }

    @Override
    public boolean updateCourseStatus(Long courseId, String status) {
        if (courseId == null || !StringUtils.hasText(status)) {
            throw new IllegalArgumentException("课程状态更新参数不能为空");
        }
        Course course = getById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        if (!"ACTIVE".equals(status) && !"OFF_SHELF".equals(status)) {
            throw new IllegalArgumentException("课程状态不合法");
        }
        if ("ACTIVE".equals(status)) {
            if (isCourseExpired(course)) {
                throw new IllegalArgumentException("已过期课程不能重新上架");
            }
            ensureNoScheduleConflict(course);
        }
        course.setStatus(status);
        return updateById(course);
    }

    @Override
    public List<CourseResponse> listManageableCourses() {
        return buildCourseResponses(list());
    }

    @Override
    public List<CourseResponse> listBookableCourses() {
        // Members only see active courses that have not ended yet.
        return buildCourseResponses(list(new LambdaQueryWrapper<Course>()
                .and((wrapper) -> wrapper.ne(Course::getStatus, "OFF_SHELF").or().isNull(Course::getStatus))
                .gt(Course::getEndTime, LocalDateTime.now())));
    }

    @Override
    public List<CourseResponse> listWithCoachName() {
        return buildCourseResponses(list());
    }

    private List<CourseResponse> buildCourseResponses(List<Course> courses) {
        Map<Long, String> coachNameMap = new HashMap<Long, String>();
        for (Coach coach : coachService.list()) {
            coachNameMap.put(coach.getId(), coach.getName());
        }

        List<CourseResponse> result = new ArrayList<CourseResponse>();
        for (Course course : courses) {
            CourseResponse item = new CourseResponse();
            item.setId(course.getId());
            item.setName(course.getName());
            item.setType(course.getType());
            item.setStartTime(course.getStartTime());
            item.setEndTime(course.getEndTime());
            item.setCoachId(course.getCoachId());
            item.setCoachName(coachNameMap.get(course.getCoachId()));
            item.setPrice(course.getPrice());
            item.setCapacity(course.getCapacity());
            item.setClassroom(course.getClassroom());
            item.setStatus(course.getStatus());
            result.add(item);
        }
        return result;
    }

    private void fillDefaults(Course course) {
        if (course.getPrice() == null) {
            course.setPrice(new BigDecimal("39.90"));
        }
        if (course.getCapacity() == null) {
            course.setCapacity(20);
        }
        if (!StringUtils.hasText(course.getClassroom())) {
            course.setClassroom("A101");
        }
        if (!StringUtils.hasText(course.getStatus())) {
            course.setStatus("ACTIVE");
        }
    }

    private void ensureNoScheduleConflict(Course course) {
        if (course.getCoachId() == null || course.getStartTime() == null || course.getEndTime() == null) {
            throw new IllegalArgumentException("课程教练、开始时间和结束时间不能为空");
        }
        if (!course.getEndTime().isAfter(course.getStartTime())) {
            throw new IllegalArgumentException("课程结束时间必须晚于开始时间");
        }
        if (coachService.getById(course.getCoachId()) == null) {
            throw new IllegalArgumentException("所选教练不存在");
        }

        // Off-shelved courses no longer participate in scheduling conflicts.
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<Course>()
                .eq(Course::getCoachId, course.getCoachId())
                .lt(Course::getStartTime, course.getEndTime())
                .gt(Course::getEndTime, course.getStartTime())
                .and((w) -> w.ne(Course::getStatus, "OFF_SHELF").or().isNull(Course::getStatus));
        if (course.getId() != null) {
            wrapper.ne(Course::getId, course.getId());
        }
        if (count(wrapper) > 0) {
            throw new IllegalArgumentException("该教练在当前时间段已有课程安排");
        }
    }

    private boolean isCourseExpired(Course course) {
        return course.getEndTime() != null && !course.getEndTime().isAfter(LocalDateTime.now());
    }
}
