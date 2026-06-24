package com.example.template.repository;

import com.example.template.entity.Comment;
import com.example.template.entity.Item;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findAllByItem(Item item);
}
