package com.example.template.service;

import com.example.template.dto.RatingRequest;
import com.example.template.dto.RatingResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Item;
import com.example.template.entity.Rating;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.RatingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingRepository ratingRepository;
    private final ItemService itemService;

    @Transactional
    public RatingResponse create(Long itemId, RatingRequest request, AppUser currentUser) {
        ensureNotBlocked(currentUser);
        Item item = itemService.getItem(itemId);
        if (ratingRepository.existsByUserAndItem(currentUser, item)) {
            throw new DuplicateResourceException("User already rated this item");
        }
        Rating rating = Rating.builder()
                .item(item)
                .user(currentUser)
                .value(request.value())
                .build();
        return toResponse(ratingRepository.save(rating));
    }

    @Transactional
    public RatingResponse update(Long itemId, RatingRequest request, AppUser currentUser) {
        ensureNotBlocked(currentUser);
        Item item = itemService.getItem(itemId);
        Rating rating = ratingRepository.findByUserAndItem(currentUser, item)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found"));
        rating.setValue(request.value());
        return toResponse(rating);
    }

    public Double getAverage(Long itemId) {
        Item item = itemService.getItem(itemId);
        Double average = ratingRepository.averageRatingByItem(item);
        return average == null ? 0.0 : average;
    }

    private RatingResponse toResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getItem().getId(),
                rating.getUser().getId(),
                rating.getValue());
    }

    private void ensureNotBlocked(AppUser user) {
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked user cannot perform this action");
        }
    }
}
