package com.example.template.controller;

import com.example.template.dto.CommentRequest;
import com.example.template.dto.CommentResponse;
import com.example.template.entity.AppUser;
import com.example.template.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/items/{itemId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable Long itemId,
                                  @Valid @RequestBody CommentRequest request,
                                  @AuthenticationPrincipal AppUser currentUser) {
        return commentService.create(itemId, request, currentUser);
    }

    @PutMapping("/comments/{commentId}")
    public CommentResponse update(@PathVariable Long commentId,
                                  @Valid @RequestBody CommentRequest request,
                                  @AuthenticationPrincipal AppUser currentUser) {
        return commentService.update(commentId, request, currentUser);
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long commentId, @AuthenticationPrincipal AppUser currentUser) {
        commentService.delete(commentId, currentUser);
    }
}
