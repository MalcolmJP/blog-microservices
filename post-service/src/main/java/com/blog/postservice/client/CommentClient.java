package com.blog.postservice.client;

import com.blog.postservice.dto.CommentDTO;
import com.blog.postservice.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;


@Component
public class CommentClient {

    private final RestClient restClient;

    public CommentClient(RestClient.Builder builder,
                         @Value("${services.comment-service.url}") String commentServiceUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        this.restClient = builder.baseUrl(commentServiceUrl).requestFactory(requestFactory).build();
    }

    public List<CommentDTO> getCommentsForPost(Long postId) {
        try {
            List<CommentDTO> comments = restClient.get()
                    .uri("/comments/{postId}", postId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<CommentDTO>>() {
                    });
            return comments != null ? comments : List.of();
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("comment-service", e);
        }
    }
}
