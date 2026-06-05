package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.entity.CourseBooking;
import com.graduation.gym.mapper.CourseBookingMapper;
import com.graduation.gym.service.CourseBookingService;
import org.springframework.stereotype.Service;

@Service
public class CourseBookingServiceImpl extends ServiceImpl<CourseBookingMapper, CourseBooking> implements CourseBookingService {
}
