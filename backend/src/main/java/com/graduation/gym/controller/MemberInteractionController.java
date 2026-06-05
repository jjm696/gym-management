package com.graduation.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.gym.auth.RoleRequired;
import com.graduation.gym.auth.SecurityContext;
import com.graduation.gym.common.ApiResponse;
import com.graduation.gym.dto.CourseBookingResponse;
import com.graduation.gym.dto.GoodsOrderResponse;
import com.graduation.gym.entity.Course;
import com.graduation.gym.entity.CourseBooking;
import com.graduation.gym.entity.Goods;
import com.graduation.gym.entity.GoodsOrder;
import com.graduation.gym.service.CourseBookingService;
import com.graduation.gym.service.CourseService;
import com.graduation.gym.service.GoodsOrderService;
import com.graduation.gym.service.GoodsService;
import com.graduation.gym.service.MemberCardService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member-actions")
@RoleRequired({"MEMBER"})
public class MemberInteractionController {
    private final CourseService courseService;
    private final CourseBookingService courseBookingService;
    private final GoodsService goodsService;
    private final GoodsOrderService goodsOrderService;
    private final MemberCardService memberCardService;

    public MemberInteractionController(CourseService courseService,
                                       CourseBookingService courseBookingService,
                                       GoodsService goodsService,
                                       GoodsOrderService goodsOrderService,
                                       MemberCardService memberCardService) {
        this.courseService = courseService;
        this.courseBookingService = courseBookingService;
        this.goodsService = goodsService;
        this.goodsOrderService = goodsOrderService;
        this.memberCardService = memberCardService;
    }

    @PostMapping("/courses/{courseId}/book")
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<Map<String, Object>> bookCourse(@PathVariable Long courseId) {
        Long userId = SecurityContext.get().getUserId();
        Course course = courseService.getById(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在");
        }
        if ("OFF_SHELF".equals(course.getStatus())) {
            throw new IllegalArgumentException("该课程已下架，无法预约");
        }
        if (course.getEndTime() != null && !course.getEndTime().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("该课程已过期，无法预约");
        }
        // Prevent duplicate bookings for the same member and the same course.
        boolean exists = courseBookingService.count(new LambdaQueryWrapper<CourseBooking>()
                .eq(CourseBooking::getUserId, userId)
                .eq(CourseBooking::getCourseId, courseId)) > 0;
        if (exists) {
            throw new IllegalArgumentException("该课程已预约，无需重复预约");
        }

        BigDecimal amount = course.getPrice() == null ? new BigDecimal("39.90") : course.getPrice();
        // Booking and goods purchase both reuse the member card balance as the
        // only payment source, which keeps the accounting path simple.
        CourseBooking booking = new CourseBooking();
        booking.setUserId(userId);
        booking.setCourseId(courseId);
        booking.setAmount(amount);
        booking.setCreatedAt(LocalDateTime.now());
        courseBookingService.save(booking);
        memberCardService.deductBalance(userId, amount, "COURSE_BOOKING", booking.getId(), "课程预约：" + course.getName());

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("courseId", courseId);
        result.put("amount", amount);
        result.put("message", "课程预约成功");
        return ApiResponse.ok(result);
    }

    @PostMapping("/goods/{goodsId}/buy")
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<Map<String, Object>> buyGoods(@PathVariable Long goodsId, @RequestParam Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("购买数量必须大于 0");
        }
        Long userId = SecurityContext.get().getUserId();
        Goods goods = goodsService.getById(goodsId);
        if (goods == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        BigDecimal amount = goods.getPrice().multiply(new BigDecimal(quantity));
        // Stock deduction happens in the same request flow so the order and
        // inventory stay consistent from the member's perspective.
        GoodsOrder order = new GoodsOrder();
        order.setUserId(userId);
        order.setGoodsId(goodsId);
        order.setQuantity(quantity);
        order.setAmount(amount);
        order.setCreatedAt(LocalDateTime.now());
        goodsOrderService.save(order);
        memberCardService.deductBalance(userId, amount, "GOODS_PURCHASE", order.getId(), "商品购买：" + goods.getName() + " x " + quantity);
        goodsService.deductStock(goodsId, quantity);

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("goodsId", goodsId);
        result.put("quantity", quantity);
        result.put("amount", amount);
        result.put("message", "商品购买成功");
        return ApiResponse.ok(result);
    }

    @GetMapping("/course-bookings")
    public ApiResponse<List<CourseBookingResponse>> listCourseBookings() {
        Long userId = SecurityContext.get().getUserId();
        List<CourseBookingResponse> result = new ArrayList<CourseBookingResponse>();
        for (CourseBooking booking : courseBookingService.list(new LambdaQueryWrapper<CourseBooking>()
                .eq(CourseBooking::getUserId, userId)
                .orderByDesc(CourseBooking::getCreatedAt))) {
            Course course = courseService.getById(booking.getCourseId());
            CourseBookingResponse item = new CourseBookingResponse();
            item.setId(booking.getId());
            item.setCourseId(booking.getCourseId());
            item.setCourseName(course == null ? "已删除课程" : course.getName());
            item.setAmount(booking.getAmount());
            item.setCreatedAt(booking.getCreatedAt());
            result.add(item);
        }
        return ApiResponse.ok(result);
    }

    @GetMapping("/goods-orders")
    public ApiResponse<List<GoodsOrderResponse>> listGoodsOrders() {
        Long userId = SecurityContext.get().getUserId();
        List<GoodsOrderResponse> result = new ArrayList<GoodsOrderResponse>();
        for (GoodsOrder order : goodsOrderService.list(new LambdaQueryWrapper<GoodsOrder>()
                .eq(GoodsOrder::getUserId, userId)
                .orderByDesc(GoodsOrder::getCreatedAt))) {
            Goods goods = goodsService.getById(order.getGoodsId());
            GoodsOrderResponse item = new GoodsOrderResponse();
            item.setId(order.getId());
            item.setGoodsId(order.getGoodsId());
            item.setGoodsName(goods == null ? "-" : goods.getName());
            item.setQuantity(order.getQuantity());
            item.setAmount(order.getAmount());
            item.setCreatedAt(order.getCreatedAt());
            result.add(item);
        }
        return ApiResponse.ok(result);
    }
}
