package com.example.demo.repos;

import com.example.demo.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepo extends JpaRepository<Comment, Integer> {

    List<Comment> findByProvider_IdOrderByDateCreatedAsc(int providerId);
}
