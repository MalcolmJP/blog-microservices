package com.blog.postservice.event;

import com.blog.postservice.config.RabbitMQConfig;
import com.blog.postservice.service.PostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PostEventListener {

    private static final Logger log = LoggerFactory.getLogger(PostEventListener.class);

    private final PostService postService;

    public PostEventListener(PostService postService) {
        this.postService = postService;
    }

    @RabbitListener(queues = RabbitMQConfig.USER_DELETED_QUEUE)
    public void onUserDeleted(UserDeletedEvent event) {
        log.info("Received user.deleted: {}", event);
        postService.deletePostsByAuthor(event.userId());
    }

    @RabbitListener(queues = RabbitMQConfig.COMMENT_CREATED_QUEUE)
    public void onCommentCreated(CommentEvent event) {
        log.info("Received comment.created: {}", event);
        postService.incrementCommentCount(event.postId());
    }

    @RabbitListener(queues = RabbitMQConfig.COMMENT_DELETED_QUEUE)
    public void onCommentDeleted(CommentEvent event) {
        log.info("Received comment.deleted: {}", event);
        postService.decrementCommentCount(event.postId());
    }
}
