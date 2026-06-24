package com.example.template.service;

import com.example.template.dto.CommentRequest;
import com.example.template.dto.CommentResponse;
import com.example.template.entity.AppUser;
import com.example.template.entity.Comment;
import com.example.template.entity.Item;
import com.example.template.enums.RoleName;
import com.example.template.exception.BlockedUserException;
import com.example.template.exception.ForbiddenException;
import com.example.template.exception.ResourceNotFoundException;
import com.example.template.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ItemService itemService;

    @Transactional
    public CommentResponse create(Long itemId, CommentRequest request, AppUser currentUser) {
        ensureNotBlocked(currentUser);
        Item item = itemService.getItem(itemId);
        Comment comment = Comment.builder()
                .content(request.content())
                .item(item)
                .user(currentUser)
                .build();
        return toResponse(commentRepository.save(comment));
    }

    @Transactional
    public CommentResponse update(Long commentId, CommentRequest request, AppUser currentUser) {
        Comment comment = getComment(commentId);
        ensureOwnerOrAdmin(comment, currentUser);
        comment.setContent(request.content());
        return toResponse(comment);
    }

    @Transactional
    public void delete(Long commentId, AppUser currentUser) {
        Comment comment = getComment(commentId);
        ensureOwnerOrAdmin(comment, currentUser);
        commentRepository.delete(comment);
    }

    private Comment getComment(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
    }

    private CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getItem().getId(),
                comment.getUser().getId(),
                comment.getUser().getUsername(),
                comment.getCreatedAt(),
                comment.getUpdatedAt());
    }

    private void ensureOwnerOrAdmin(Comment comment, AppUser user) {
        if (!comment.getUser().getId().equals(user.getId()) && !isAdmin(user)) {
            throw new ForbiddenException("You can manage only your own comments");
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
