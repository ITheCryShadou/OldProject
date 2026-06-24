package com.example.template.controller;

import com.example.template.dto.RatingRequest;
import com.example.template.dto.RatingResponse;
import com.example.template.entity.AppUser;
import com.example.template.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items/{itemId}/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RatingResponse create(@PathVariable Long itemId,
                                 @Valid @RequestBody RatingRequest request,
                                 @AuthenticationPrincipal AppUser currentUser) {
        return ratingService.create(itemId, request, currentUser);
    }

    @PutMapping
    public RatingResponse update(@PathVariable Long itemId,
                                 @Valid @RequestBody RatingRequest request,
                                 @AuthenticationPrincipal AppUser currentUser) {
        return ratingService.update(itemId, request, currentUser);
    }

    @GetMapping("/average")
    public Double average(@PathVariable Long itemId) {
        return ratingService.getAverage(itemId);
    }
}
