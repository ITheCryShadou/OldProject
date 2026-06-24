package com.example.template.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ItemUpdateRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 3000) String description,
        @NotNull Long categoryId) {
}
