package com.example.template.dto;

import java.time.LocalDateTime;

public record FavoriteResponse(Long id, Long itemId, String itemTitle, Long userId, LocalDateTime createdAt) {
}
