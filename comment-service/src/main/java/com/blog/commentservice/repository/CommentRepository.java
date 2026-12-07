package com.blog.commentservice.repository;

import com.blog.commentservice.entity.Comment;
import com.blog.commentservice.entity.CommentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostIdAndStatusOrderByCommentDateAsc(Long postId, CommentStatus status);

    List<Comment> findByStatusOrderByCommentDateAsc(CommentStatus status);

    List<Comment> findByPostId(Long postId);

    List<Comment> findByUserId(Long userId);
}
