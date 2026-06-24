package com.example.template.service;

import com.example.template.dto.ItemCreateRequest;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.ItemUpdateRequest;
import com.example.template.entity.AppUser;
import com.example.template.entity.Category;
import com.example.template.entity.Item;
import com.example.template.enums.ItemStatus;
import com.example.template.enums.RoleName;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.ForbiddenException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import com.example.template.specification.ItemSpecification;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final RatingRepository ratingRepository;
    private final CategoryService categoryService;

    @Transactional
    public ItemResponse create(ItemCreateRequest request, AppUser currentUser) {
        ensureNotBlocked(currentUser);
        Category category = categoryService.getCategory(request.categoryId());
        if (!category.isActive()) {
            throw new ResourceNotFoundException("Category is not active");
        }
        Item item = Item.builder()
                .title(request.title())
                .description(request.description())
                .category(category)
                .user(currentUser)
                .status(ItemStatus.ACTIVE)
                .build();
        return toResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse update(Long id, ItemUpdateRequest request, AppUser currentUser) {
        Item item = getItem(id);
        ensureOwnerOrAdmin(item, currentUser);
        Category category = categoryService.getCategory(request.categoryId());
        item.setTitle(request.title());
        item.setDescription(request.description());
        item.setCategory(category);
        return toResponse(item);
    }

    @Transactional
    public void archive(Long id, AppUser currentUser) {
        Item item = getItem(id);
        ensureOwnerOrAdmin(item, currentUser);
        item.setStatus(ItemStatus.ARCHIVED);
    }

    @Transactional
    public ItemResponse changeStatus(Long id, ItemStatus status) {
        Item item = getItem(id);
        item.setStatus(status);
        return toResponse(item);
    }

    public ItemResponse getById(Long id) {
        return toResponse(getItem(id));
    }

    public Page<ItemResponse> getAll(
            int page,
            int size,
            String sortBy,
            String sortDirection,
            Long categoryId,
            Long userId,
            ItemStatus status,
            String keyword,
            Integer minRating,
            LocalDateTime createdAfter,
            LocalDateTime createdBefore) {
        Sort sort = Sort.by(resolveSortField(sortBy));
        sort = "desc".equalsIgnoreCase(sortDirection) ? sort.descending() : sort.ascending();
        PageRequest pageRequest = PageRequest.of(page, size, sort);
        return itemRepository.findAll(
                        ItemSpecification.withFilters(categoryId, userId, status, keyword, minRating, createdAfter, createdBefore),
                        pageRequest)
                .map(this::toResponse);
    }

    public List<ItemResponse> getMyItems(AppUser currentUser) {
        return itemRepository.findAllByUser(currentUser).stream()
                .map(this::toResponse)
                .toList();
    }

    public Item getItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));
    }

    public ItemResponse toResponse(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getStatus(),
                item.getCategory().getId(),
                item.getCategory().getName(),
                item.getUser().getId(),
                item.getUser().getUsername(),
                ratingRepository.averageRatingByItem(item),
                item.getCreatedAt(),
                item.getUpdatedAt());
    }

    private String resolveSortField(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return "createdAt";
        }
        return switch (sortBy) {
            case "title", "createdAt", "updatedAt", "status" -> sortBy;
            default -> "createdAt";
        };
    }

    private void ensureOwnerOrAdmin(Item item, AppUser user) {
        if (!item.getUser().getId().equals(user.getId()) && !isAdmin(user)) {
            throw new ForbiddenException("You can manage only your own items");
        }
    }

    private boolean isAdmin(AppUser user) {
        return user.getRoles().stream().anyMatch(role -> role.getName() == RoleName.ADMIN);
    }

    private void ensureNotBlocked(AppUser user) {
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked user cannot perform this action");
        }
    }
}
