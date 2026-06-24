package com.example.template.service;

import com.example.template.dto.CategoryRequest;
import com.example.template.dto.CategoryResponse;
import com.example.template.entity.Category;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.BadRequestException;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CategoryRepository;
import com.example.template.repository.ItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll().stream()
                .filter(Category::isActive)
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Category already exists");
        }
        Category category = Category.builder()
                .name(request.name())
                .description(request.description())
                .active(true)
                .build();
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        categoryRepository.findByName(request.name())
                .filter(found -> !found.getId().equals(id))
                .ifPresent(found -> {
                    throw new DuplicateResourceException("Category already exists");
                });
        category.setName(request.name());
        category.setDescription(request.description());
        return toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = getCategory(id);
        long activeItems = itemRepository.countByCategoryAndStatus(category, ItemStatus.ACTIVE);
        if (activeItems > 0) {
            throw new BadRequestException("Category cannot be deleted while it has active items");
        }
        category.setActive(false);
    }

    public Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(), category.isActive());
    }
}
