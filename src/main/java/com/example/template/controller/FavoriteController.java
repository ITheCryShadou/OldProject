package com.example.template.controller;

import com.example.template.dto.FavoriteResponse;
import com.example.template.entity.AppUser;
import com.example.template.service.FavoriteService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/items/{itemId}/favorites")
    @ResponseStatus(HttpStatus.CREATED)
    public FavoriteResponse add(@PathVariable Long itemId, @AuthenticationPrincipal AppUser currentUser) {
        return favoriteService.add(itemId, currentUser);
    }

    @DeleteMapping("/items/{itemId}/favorites")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long itemId, @AuthenticationPrincipal AppUser currentUser) {
        favoriteService.remove(itemId, currentUser);
    }

    @GetMapping("/favorites/my")
    public List<FavoriteResponse> myFavorites(@AuthenticationPrincipal AppUser currentUser) {
        return favoriteService.getMyFavorites(currentUser);
    }
}
