package com.card.trade.controller;

import com.card.trade.entity.Review;
import com.card.trade.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public Map<String, Object> createReview(@RequestBody Review review) {
        Review createdReview = reviewService.createReview(review);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", createdReview);
        result.put("message", "评价创建成功");
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getReviewsByUserId(@PathVariable Long userId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Review> reviews = reviewService.getReviewsByUserId(userId, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", reviews);
        return result;
    }

    @GetMapping("/target/{targetUserId}")
    public Map<String, Object> getReviewsByTargetUserId(@PathVariable Long targetUserId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Review> reviews = reviewService.getReviewsByTargetUserId(targetUserId, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", reviews);
        return result;
    }

    @GetMapping("/order/{orderId}")
    public Review getReviewByOrderId(@PathVariable Long orderId) {
        return reviewService.getReviewByOrderId(orderId);
    }
}
