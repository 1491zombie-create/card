package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Review;
import com.card.trade.mapper.ReviewMapper;
import com.card.trade.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Review> getReviewsByUserId(Long userId, int page, int size) {
        Page<Review> reviewPage = new Page<>(page, size);
        return baseMapper.selectPage(reviewPage, new QueryWrapper<Review>().eq("user_id", userId));
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Review> getReviewsByTargetUserId(Long targetUserId, int page, int size) {
        Page<Review> reviewPage = new Page<>(page, size);
        return baseMapper.selectPage(reviewPage, new QueryWrapper<Review>().eq("target_user_id", targetUserId));
    }

    @Override
    public Review createReview(Review review) {
        review.setCreateTime(new Date());
        save(review);
        return review;
    }

    @Override
    public Review getReviewByOrderId(Long orderId) {
        return baseMapper.selectOne(new QueryWrapper<Review>().eq("order_id", orderId));
    }
}
