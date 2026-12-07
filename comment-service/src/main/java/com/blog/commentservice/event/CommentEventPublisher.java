package com.blog.commentservice.event;

import com.blog.commentservice.config.RabbitMQConfig;
import com.blog.commentservice.entity.Comment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Sends events to RabbitMQ, only after the database transaction has committed.
 */
@Component
public class CommentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(CommentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public CommentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCommentCreated(Comment comment) {
        sendAfterCommit(RabbitMQConfig.COMMENT_CREATED_KEY, toEvent(comment));
    }

    public void publishCommentDeleted(Comment comment) {
        sendAfterCommit(RabbitMQConfig.COMMENT_DELETED_KEY, toEvent(comment));
    }

    private CommentEvent toEvent(Comment comment) {
        return new CommentEvent(comment.getId(), comment.getPostId(), comment.getUserId());
    }

    private void sendAfterCommit(String routingKey, Object event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(routingKey, event);
                }
            });
        } else {
            send(routingKey, event);
        }
    }

    private void send(String routingKey, Object event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, event);
            log.info("Published event [{}]: {}", routingKey, event);
        } catch (AmqpException e) {
            log.error("Could not publish event [{}]: {}", routingKey, e.getMessage());
        }
    }
}
