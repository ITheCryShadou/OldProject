package com.example.template.service;

import com.example.template.dto.FavoriteResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Favorite;
import com.example.template.entity.Item;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.DuplicateResourceException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.FavoriteRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;
    private final ItemService itemService;

    @Transactional
    public FavoriteResponse add(Long itemId, AppUser currentUser) {
        ensureNotBlocked(currentUser);
        Item item = itemService.getItem(itemId);
        if (favoriteRepository.existsByUserAndItem(currentUser, item)) {
            throw new DuplicateResourceException("Item is already in favorites");
        }
        Favorite favorite = Favorite.builder()
                .item(item)
                .user(currentUser)
                .build();
        return toResponse(favoriteRepository.save(favorite));
    }

    @Transactional
    public void remove(Long itemId, AppUser currentUser) {
        Item item = itemService.getItem(itemId);
        Favorite favorite = favoriteRepository.findByUserAndItem(currentUser, item)
                .orElseThrow(() -> new ResourceNotFoundException("Favorite not found"));
        favoriteRepository.delete(favorite);
    }

    public List<FavoriteResponse> getMyFavorites(AppUser currentUser) {
        return favoriteRepository.findAllByUser(currentUser).stream()
                .map(this::toResponse)
                .toList();
    }

    private FavoriteResponse toResponse(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getId(),
                favorite.getItem().getId(),
                favorite.getItem().getTitle(),
                favorite.getUser().getId(),
                favorite.getCreatedAt());
    }

    private void ensureNotBlocked(AppUser user) {
        if (user.isBlocked()) {
            throw new BlockedUserException("Blocked user cannot perform this action");
        }
    }
}
