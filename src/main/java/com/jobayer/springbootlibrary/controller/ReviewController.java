package com.jobayer.springbootlibrary.controller;

import jakarta.validation.Valid;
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
    public boolean reviewBookByUser(@AuthenticationPrincipal User user, @RequestParam Long bookId) {
        return reviewService.userReviewListed(user.getEmail(), bookId);
    }

    @PostMapping
    public void postReview(@AuthenticationPrincipal User user, @Valid @RequestBody ReviewRequest reviewRequest) {
        reviewService.postReview(user.getEmail(), reviewRequest);
    }
}
