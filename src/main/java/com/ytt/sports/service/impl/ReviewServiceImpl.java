package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Review;
import com.ytt.sports.mapper.ReviewMapper;
import com.ytt.sports.service.ReviewService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {
    @Override
    public List<Review> listByVenue(Long venueId) {
        return list(new LambdaQueryWrapper<Review>().eq(Review::getVenueId, venueId));
    }

    @Override
    public List<Review> listByUser(Long userId) {
        return list(new LambdaQueryWrapper<Review>().eq(Review::getUserId, userId));
    }
}
