package com.ytt.sports.controller;

import com.ytt.sports.entity.Review;
import com.ytt.sports.entity.User;
import com.ytt.sports.service.ReviewService;
import com.ytt.sports.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;
    private final UserService userService;

    public ReviewController(ReviewService reviewService, UserService userService) {
        this.reviewService = reviewService;
        this.userService = userService;
    }

    @PostMapping
    public Review create(@RequestBody Review r, Authentication auth) {
        String username = auth.getName();
        User u = userService.findByUsername(username);
        r.setUserId(u.getId());
        reviewService.save(r);
        return r;
    }

    @GetMapping("/venue/{venueId}")
    public List<Review> listByVenue(@PathVariable Long venueId) {
        return reviewService.listByVenue(venueId);
    }

    @GetMapping("/me")
    public List<Review> listMine(Authentication auth) {
        String username = auth.getName();
        User u = userService.findByUsername(username);
        return reviewService.listByUser(u.getId());
    }
}
