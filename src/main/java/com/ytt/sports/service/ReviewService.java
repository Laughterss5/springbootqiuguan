package com.ytt.sports.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ytt.sports.entity.Review;

import java.util.List;

public interface ReviewService extends IService<Review> {
    List<Review> listByVenue(Long venueId);

    List<Review> listByUser(Long userId);
}
