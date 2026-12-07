package com.blog.commentservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Comment Service messaging:
 *  - publishes:  comment.created, comment.deleted
 *  - listens to: user.deleted, post.deleted
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "blog.exchange";

    public static final String COMMENT_CREATED_KEY = "comment.created";
    public static final String COMMENT_DELETED_KEY = "comment.deleted";
    public static final String USER_DELETED_KEY = "user.deleted";
    public static final String POST_DELETED_KEY = "post.deleted";

    public static final String USER_DELETED_QUEUE = "comment-service.user-deleted";
    public static final String POST_DELETED_QUEUE = "comment-service.post-deleted";

    @Bean
    public TopicExchange blogExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue userDeletedQueue() {
        return new Queue(USER_DELETED_QUEUE, true);
    }

    @Bean
    public Queue postDeletedQueue() {
        return new Queue(POST_DELETED_QUEUE, true);
    }

    @Bean
    public Binding userDeletedBinding() {
        return BindingBuilder.bind(userDeletedQueue()).to(blogExchange()).with(USER_DELETED_KEY);
    }

    @Bean
    public Binding postDeletedBinding() {
        return BindingBuilder.bind(postDeletedQueue()).to(blogExchange()).with(POST_DELETED_KEY);
    }

    /** Events are sent as JSON. Each service maps the JSON to its own event class. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        typeMapper.setTrustedPackages("*");

        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
