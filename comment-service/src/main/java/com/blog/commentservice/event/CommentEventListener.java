package com.blog.commentservice.event;

import com.blog.commentservice.config.RabbitMQConfig;
import com.blog.commentservice.service.CommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Asynchronous communication: reacts to events published by the other services.
 */
@Component
public class CommentEventListener {

    private static final Logger log = LoggerFactory.getLogger(CommentEventListener.class);

    private final CommentService commentService;

    public CommentEventListener(CommentService commentService) {
        this.commentService = commentService;
    }

    /** A user was deleted in UserService -> delete all of their comments. */
    @RabbitListener(queues = RabbitMQConfig.USER_DELETED_QUEUE)
    public void onUserDeleted(UserDeletedEvent event) {
        log.info("Received user.deleted: {}", event);
        commentService.deleteCommentsByUser(event.userId());
    }

    /** A post was deleted in PostService -> delete all comments on that post. */
    @RabbitListener(queues = RabbitMQConfig.POST_DELETED_QUEUE)
    public void onPostDeleted(PostDeletedEvent event) {
        log.info("Received post.deleted: {}", event);
        commentService.deleteCommentsByPost(event.postId());
    }
}
