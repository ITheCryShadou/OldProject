package com.example.template.dto;

import com.example.template.enums.ItemStatus;
import java.time.LocalDateTime;

public record ItemFilterRequest(
        Long categoryId,
        Long userId,
        ItemStatus status,
        String keyword,
        Integer minRating,
        LocalDateTime createdAfter,
        LocalDateTime createdBefore) {
}
