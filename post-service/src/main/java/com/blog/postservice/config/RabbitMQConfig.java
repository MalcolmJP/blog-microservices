package com.blog.postservice.config;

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


@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "blog.exchange";

    public static final String POST_DELETED_KEY = "post.deleted";
    public static final String USER_DELETED_KEY = "user.deleted";
    public static final String COMMENT_CREATED_KEY = "comment.created";
    public static final String COMMENT_DELETED_KEY = "comment.deleted";

    public static final String USER_DELETED_QUEUE = "post-service.user-deleted";
    public static final String COMMENT_CREATED_QUEUE = "post-service.comment-created";
    public static final String COMMENT_DELETED_QUEUE = "post-service.comment-deleted";

    @Bean
    public TopicExchange blogExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue userDeletedQueue() {
        return new Queue(USER_DELETED_QUEUE, true);
    }

    @Bean
    public Queue commentCreatedQueue() {
        return new Queue(COMMENT_CREATED_QUEUE, true);
    }

    @Bean
    public Queue commentDeletedQueue() {
        return new Queue(COMMENT_DELETED_QUEUE, true);
    }

    @Bean
    public Binding userDeletedBinding() {
        return BindingBuilder.bind(userDeletedQueue()).to(blogExchange()).with(USER_DELETED_KEY);
    }

    @Bean
    public Binding commentCreatedBinding() {
        return BindingBuilder.bind(commentCreatedQueue()).to(blogExchange()).with(COMMENT_CREATED_KEY);
    }

    @Bean
    public Binding commentDeletedBinding() {
        return BindingBuilder.bind(commentDeletedQueue()).to(blogExchange()).with(COMMENT_DELETED_KEY);
    }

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
