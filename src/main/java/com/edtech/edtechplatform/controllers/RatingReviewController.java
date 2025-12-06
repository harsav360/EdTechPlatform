package com.edtech.edtechplatform.controllers;

import com.edtech.edtechplatform.dtos.RatingRequestDto;
import com.edtech.edtechplatform.service.RatingReviewService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/review")
@RequiredArgsConstructor
public class RatingReviewController {

    private final RatingReviewService ratingReviewService;

    @PostMapping("/create")
    public ResponseEntity<?> createRating(@RequestBody RatingRequestDto request, HttpServletRequest servletRequest) {
        return ratingReviewService.createRating(request, servletRequest);
    }

    @PostMapping("/average")
    public ResponseEntity<?> getAverageRating(@RequestBody RatingRequestDto request) {
        return ratingReviewService.getAverageRating(request.getCourseId());
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllRatings() {
        return ratingReviewService.getAllRatings();
    }
}