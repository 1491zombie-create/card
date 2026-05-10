package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Review;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface ReviewService extends IService<Review> {
    IPage<Review> getReviewsByUserId(Long userId, int page, int size);
    IPage<Review> getReviewsByTargetUserId(Long targetUserId, int page, int size);
    Review createReview(Review review);
    Review getReviewByOrderId(Long orderId);
}
