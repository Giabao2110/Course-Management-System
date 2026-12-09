package com.example.course_management_system.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.course_management_system.models.Reviews;
import com.example.course_management_system.repositories.ReviewRepository;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewService reviewService;

    private static Reviews review(int rating) {
        Reviews r = new Reviews();
        r.setRating(rating);
        return r;
    }

    @Test
    @DisplayName("Average rating is 0.0 when a course has no reviews")
    void averageIsZeroWithoutReviews() {
        when(reviewRepository.findByCourse_CourseId(7)).thenReturn(Collections.emptyList());

        assertEquals(0.0, reviewService.calculateAverageRating(7));
    }

    @Test
    @DisplayName("Average rating is rounded to one decimal place")
    void averageIsRoundedToOneDecimal() {
        // (5 + 4 + 4) / 3 = 4.333... -> 4.3
        when(reviewRepository.findByCourse_CourseId(7)).thenReturn(List.of(review(5), review(4), review(4)));

        assertEquals(4.3, reviewService.calculateAverageRating(7));
    }

    @Test
    @DisplayName("Review count is delegated to the repository")
    void reviewCountComesFromRepository() {
        when(reviewRepository.countByCourse_CourseId(7)).thenReturn(12);

        assertEquals(12, reviewService.getReviewCount(7));
    }
}
