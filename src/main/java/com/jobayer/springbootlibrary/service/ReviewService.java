package com.jobayer.springbootlibrary.service;

import com.jobayer.springbootlibrary.dao.BookRepository;
import com.jobayer.springbootlibrary.dao.ReviewRepository;
import com.jobayer.springbootlibrary.entity.Review;
import com.jobayer.springbootlibrary.exception.BusinessRuleException;
import com.jobayer.springbootlibrary.exception.NotFoundException;
import com.jobayer.springbootlibrary.requestmodels.ReviewRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Clock;
import java.time.LocalDate;

@Service
@Transactional
public class ReviewService {

    private final BookRepository bookRepository;
    private final ReviewRepository reviewRepository;
    private final Clock clock;

    public ReviewService(BookRepository bookRepository, ReviewRepository reviewRepository, Clock clock) {
        this.bookRepository = bookRepository;
        this.reviewRepository = reviewRepository;
        this.clock = clock;
    }

    public void postReview(String userEmail, ReviewRequest request) {
        if (!bookRepository.existsById(request.getBookId())) {
            throw new NotFoundException("Book " + request.getBookId() + " not found.");
        }
        if (reviewRepository.findByUserEmailAndBookId(userEmail, request.getBookId()) != null) {
            throw new BusinessRuleException("Review exists", "You have already reviewed this book.");
        }

        Review review = new Review();
        review.setBookId(request.getBookId());
        review.setRating(request.getRating());
        review.setUserEmail(userEmail);
        if (StringUtils.hasText(request.getReviewDescription())) {
            review.setReviewDescription(request.getReviewDescription().trim());
        }
        review.setDate(LocalDate.now(clock));
        reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public boolean userReviewListed(String userEmail, Long bookId) {
        return reviewRepository.findByUserEmailAndBookId(userEmail, bookId) != null;
    }
}
