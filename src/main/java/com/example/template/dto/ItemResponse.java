package com.example.template.dto;

import com.example.template.enums.ItemStatus;
import java.time.LocalDateTime;

public record ItemResponse(
        Long id,
        String title,
        String description,
        ItemStatus status,
        Long categoryId,
        String categoryName,
        Long userId,
        String username,
        Double averageRating,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
