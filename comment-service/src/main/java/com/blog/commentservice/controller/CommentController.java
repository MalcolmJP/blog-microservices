package com.blog.commentservice.controller;

import com.blog.commentservice.dto.CommentDTO;
import com.blog.commentservice.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /** POST /comments - add a comment (user and post validated via UserService and PostService) */
    @PostMapping
    public ResponseEntity<CommentDTO> addComment(@Valid @RequestBody CommentDTO commentDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.addComment(commentDTO));
    }

    /** GET /comments/{postId} - visible comments of a post */
    @GetMapping("/{postId}")
    public ResponseEntity<List<CommentDTO>> getCommentsByPost(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getCommentsByPost(postId));
    }

    /** GET /comments/flagged - moderation queue */
    @GetMapping("/flagged")
    public ResponseEntity<List<CommentDTO>> getFlaggedComments() {
        return ResponseEntity.ok(commentService.getFlaggedComments());
    }

    /** PUT /comments/{id}/approve - moderator approves a comment */
    @PutMapping("/{id}/approve")
    public ResponseEntity<CommentDTO> approveComment(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.approveComment(id));
    }

    /** PUT /comments/{id}/reject - moderator hides a comment */
    @PutMapping("/{id}/reject")
    public ResponseEntity<CommentDTO> rejectComment(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.rejectComment(id));
    }

    /** DELETE /comments/{id} - delete a comment (publishes "comment.deleted") */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
}
