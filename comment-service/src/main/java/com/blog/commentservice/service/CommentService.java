package com.blog.commentservice.service;

import com.blog.commentservice.client.PostClient;
import com.blog.commentservice.client.UserClient;
import com.blog.commentservice.dto.CommentDTO;
import com.blog.commentservice.entity.Comment;
import com.blog.commentservice.entity.CommentStatus;
import com.blog.commentservice.event.CommentEventPublisher;
import com.blog.commentservice.exception.ResourceNotFoundException;
import com.blog.commentservice.repository.CommentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class CommentService {

    private static final Logger log = LoggerFactory.getLogger(CommentService.class);

    private final CommentRepository commentRepository;
    private final UserClient userClient;
    private final PostClient postClient;
    private final CommentEventPublisher eventPublisher;
    private final List<Pattern> bannedWordPatterns;

    public CommentService(CommentRepository commentRepository,
                          UserClient userClient,
                          PostClient postClient,
                          CommentEventPublisher eventPublisher,
                          @Value("${blog.moderation.banned-words:spam,scam}") String[] bannedWords) {
        this.commentRepository = commentRepository;
        this.userClient = userClient;
        this.postClient = postClient;
        this.eventPublisher = eventPublisher;
        this.bannedWordPatterns = Arrays.stream(bannedWords)
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                .map(word -> Pattern.compile("\\b" + Pattern.quote(word) + "\\b", Pattern.CASE_INSENSITIVE))
                .toList();
    }

    public CommentDTO addComment(CommentDTO dto) {
        userClient.verifyUserExists(dto.userId());
        postClient.verifyPostExists(dto.postId());

        String text = dto.text().trim();
        CommentStatus status = containsBannedWord(text) ? CommentStatus.FLAGGED : CommentStatus.APPROVED;

        Comment saved = commentRepository.save(new Comment(text, dto.postId(), dto.userId(), status));
        eventPublisher.publishCommentCreated(saved);
        return toDTO(saved);
    }

    public List<CommentDTO> getCommentsByPost(Long postId) {
        return commentRepository.findByPostIdAndStatusOrderByCommentDateAsc(postId, CommentStatus.APPROVED)
                .stream().map(this::toDTO).toList();
    }

    public List<CommentDTO> getFlaggedComments() {
        return commentRepository.findByStatusOrderByCommentDateAsc(CommentStatus.FLAGGED)
                .stream().map(this::toDTO).toList();
    }

    @Transactional
    public CommentDTO approveComment(Long id) {
        return changeStatus(id, CommentStatus.APPROVED);
    }

    @Transactional
    public CommentDTO rejectComment(Long id) {
        return changeStatus(id, CommentStatus.REJECTED);
    }

    @Transactional
    public void deleteComment(Long id) {
        Comment comment = findComment(id);
        commentRepository.delete(comment);
        eventPublisher.publishCommentDeleted(comment);
    }

    @Transactional
    public void deleteCommentsByPost(Long postId) {
        List<Comment> comments = commentRepository.findByPostId(postId);
        commentRepository.deleteAll(comments);
        log.info("Deleted {} comment(s) of deleted post {}", comments.size(), postId);
    }

    @Transactional
    public void deleteCommentsByUser(Long userId) {
        List<Comment> comments = commentRepository.findByUserId(userId);
        commentRepository.deleteAll(comments);
        comments.forEach(eventPublisher::publishCommentDeleted);
        log.info("Deleted {} comment(s) of deleted user {}", comments.size(), userId);
    }

    private CommentDTO changeStatus(Long id, CommentStatus status) {
        Comment comment = findComment(id);
        comment.setStatus(status);
        return toDTO(commentRepository.save(comment));
    }

    private Comment findComment(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
    }

    private boolean containsBannedWord(String text) {
        return bannedWordPatterns.stream().anyMatch(pattern -> pattern.matcher(text).find());
    }

    private CommentDTO toDTO(Comment comment) {
        return new CommentDTO(
                comment.getId(),
                comment.getText(),
                comment.getCommentDate(),
                comment.getPostId(),
                comment.getUserId(),
                comment.getStatus()
        );
    }
}
