package com.blog.commentservice.event;

import com.blog.commentservice.config.RabbitMQConfig;
import com.blog.commentservice.service.CommentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CommentEventListener {

    private static final Logger log = LoggerFactory.getLogger(CommentEventListener.class);

    private final CommentService commentService;

    public CommentEventListener(CommentService commentService) {
        this.commentService = commentService;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_DELETED_QUEUE)
    public void onUserDeleted(UserDeletedEvent event) {
        log.info("Received user.deleted: {}", event);
        commentService.deleteCommentsByUser(event.userId());
    }

    @RabbitListener(queues = RabbitMQConfig.POST_DELETED_QUEUE)
    public void onPostDeleted(PostDeletedEvent event) {
        log.info("Received post.deleted: {}", event);
        commentService.deleteCommentsByPost(event.postId());
    }
}
