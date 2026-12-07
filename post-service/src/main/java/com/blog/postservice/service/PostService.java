package com.blog.postservice.service;

import com.blog.postservice.client.CommentClient;
import com.blog.postservice.client.UserClient;
import com.blog.postservice.dto.CommentDTO;
import com.blog.postservice.dto.PostDTO;
import com.blog.postservice.dto.PostDetailsDTO;
import com.blog.postservice.dto.UserDTO;
import com.blog.postservice.entity.Post;
import com.blog.postservice.event.PostEventPublisher;
import com.blog.postservice.exception.ForbiddenOperationException;
import com.blog.postservice.exception.ResourceNotFoundException;
import com.blog.postservice.exception.ServiceUnavailableException;
import com.blog.postservice.repository.PostRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class PostService {

    private static final Logger log = LoggerFactory.getLogger(PostService.class);

    private final PostRepository postRepository;
    private final UserClient userClient;
    private final CommentClient commentClient;
    private final PostEventPublisher eventPublisher;

    public PostService(PostRepository postRepository,
                       UserClient userClient,
                       CommentClient commentClient,
                       PostEventPublisher eventPublisher) {
        this.postRepository = postRepository;
        this.userClient = userClient;
        this.commentClient = commentClient;
        this.eventPublisher = eventPublisher;
    }

    public PostDTO createPost(PostDTO dto) {
        userClient.getUserById(dto.authorId());
        Post post = new Post(dto.title().trim(), dto.content().trim(), dto.authorId());
        return toDTO(postRepository.save(post));
    }

    public List<PostDTO> getAllPosts() {
        return postRepository.findAllByOrderByPublishDateDesc().stream().map(this::toDTO).toList();
    }

    public PostDTO getPostById(Long id) {
        return toDTO(findPost(id));
    }

    public List<PostDTO> getPostsByAuthor(Long authorId) {
        return postRepository.findByAuthorIdOrderByPublishDateDesc(authorId).stream().map(this::toDTO).toList();
    }

    public List<PostDTO> searchPosts(String keyword) {
        return postRepository.findByTitleContainingIgnoreCaseOrderByPublishDateDesc(keyword.trim())
                .stream().map(this::toDTO).toList();
    }


    public PostDetailsDTO getPostDetails(Long id) {
        Post post = findPost(id);

        UserDTO author = null;
        try {
            author = userClient.getUserById(post.getAuthorId());
        } catch (ResourceNotFoundException | ServiceUnavailableException e) {
            log.warn("Could not load author {} for post {}: {}", post.getAuthorId(), id, e.getMessage());
        }

        List<CommentDTO> comments = List.of();
        try {
            comments = commentClient.getCommentsForPost(id);
        } catch (ServiceUnavailableException e) {
            log.warn("Could not load comments for post {}: {}", id, e.getMessage());
        }

        return new PostDetailsDTO(toDTO(post), author, comments);
    }

    @Transactional
    public PostDTO updatePost(Long id, PostDTO dto) {
        Post post = findPost(id);
        if (!post.getAuthorId().equals(dto.authorId())) {
            throw new ForbiddenOperationException("Only the author of the post can edit it");
        }
        post.setTitle(dto.title().trim());
        post.setContent(dto.content().trim());
        return toDTO(postRepository.saveAndFlush(post));
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = findPost(id);
        postRepository.delete(post);
        eventPublisher.publishPostDeleted(post.getId(), post.getAuthorId());
    }

    // ---------------- Called by PostEventListener (asynchronous) ----------------

    @Transactional
    public void deletePostsByAuthor(Long authorId) {
        List<Post> posts = postRepository.findByAuthorIdOrderByPublishDateDesc(authorId);
        postRepository.deleteAll(posts);
        for (Post post : posts) {
            eventPublisher.publishPostDeleted(post.getId(), authorId);
        }
        log.info("Deleted {} post(s) of deleted user {}", posts.size(), authorId);
    }

    @Transactional
    public void incrementCommentCount(Long postId) {
        if (postRepository.incrementCommentCount(postId) == 0) {
            log.warn("comment.created for unknown post {} - ignored", postId);
        }
    }

    @Transactional
    public void decrementCommentCount(Long postId) {
        if (postRepository.decrementCommentCount(postId) == 0) {
            log.debug("comment.deleted for post {} - nothing to update", postId);
        }
    }

    private Post findPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));
    }

    private PostDTO toDTO(Post post) {
        return new PostDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getPublishDate(),
                post.getUpdatedAt(),
                post.getAuthorId(),
                post.getCommentCount()
        );
    }
}
