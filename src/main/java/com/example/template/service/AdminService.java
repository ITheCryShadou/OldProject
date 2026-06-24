package com.example.template.service;

import com.example.template.dto.AdminUserResponse;
import com.example.template.dto.ItemResponse;
import com.example.template.dto.StatisticsResponse;
import com.example.template.entity.AppUser;
import com.example.template.enums.ItemStatus;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CommentRepository;
import com.example.template.repository.ItemRepository;
import com.example.template.repository.RatingRepository;
import com.example.template.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final CommentRepository commentRepository;
    private final RatingRepository ratingRepository;
    private final ItemService itemService;

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toAdminUserResponse)
                .toList();
    }

    @Transactional
    public AdminUserResponse blockUser(Long userId) {
        AppUser user = getUser(userId);
        user.setBlocked(true);
        return toAdminUserResponse(user);
    }

    @Transactional
    public AdminUserResponse activateUser(Long userId) {
        AppUser user = getUser(userId);
        user.setBlocked(false);
        return toAdminUserResponse(user);
    }

    @Transactional
    public void deleteAnyItem(Long id) {
        itemRepository.delete(itemService.getItem(id));
    }

    @Transactional
    public ItemResponse changeItemStatus(Long id, ItemStatus status) {
        return itemService.changeStatus(id, status);
    }

    public StatisticsResponse getStatistics() {
        Double averageRating = ratingRepository.averageRatingForAllItems();
        return new StatisticsResponse(
                userRepository.count(),
                itemRepository.count(),
                commentRepository.count(),
                averageRating == null ? 0.0 : averageRating);
    }

    private AppUser getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AdminUserResponse toAdminUserResponse(AppUser user) {
        return new AdminUserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isBlocked(),
                user.getRoles().stream().map(role -> role.getName().name()).collect(java.util.stream.Collectors.toSet()),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}
