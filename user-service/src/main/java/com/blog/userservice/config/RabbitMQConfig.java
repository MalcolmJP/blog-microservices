package com.blog.userservice.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * All services share one topic exchange: "blog.exchange".
 * The User Service only publishes the "user.deleted" event.
 */
@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "blog.exchange";
    public static final String USER_DELETED_KEY = "user.deleted";

    @Bean
    public TopicExchange blogExchange() {
        return new TopicExchange(EXCHANGE);
    }

    /** Events are sent as JSON. Receivers map the JSON to their own event class. */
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
