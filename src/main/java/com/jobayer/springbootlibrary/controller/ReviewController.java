package com.jobayer.springbootlibrary.controller;

import com.jobayer.springbootlibrary.entity.User;
import com.jobayer.springbootlibrary.requestmodels.ReviewRequest;
import com.jobayer.springbootlibrary.service.ReviewService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews/secure")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/user/book")
    public Boolean reviewBookByUser(@AuthenticationPrincipal User user, @RequestParam Long bookId) {
        return reviewService.userReviewListed(user.getEmail(), bookId);
    }

    @PostMapping
    public void postReview(@AuthenticationPrincipal User user, @RequestBody ReviewRequest reviewRequest) throws Exception {
        reviewService.postReview(user.getEmail(), reviewRequest);
    }
}
