package com.example.template.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String content,
        Long itemId,
        Long userId,
        String username,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {
}
