package com.blog.commentservice.client;

import com.blog.commentservice.exception.ResourceNotFoundException;
import com.blog.commentservice.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Synchronous REST client for the Post Service.
 */
@Component
public class PostClient {

    private final RestClient restClient;

    public PostClient(RestClient.Builder builder,
                      @Value("${services.post-service.url}") String postServiceUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        this.restClient = builder.baseUrl(postServiceUrl).requestFactory(requestFactory).build();
    }

    /** Calls GET /posts/{id}. Throws 404 if the post does not exist, 503 if the service is down. */
    public void verifyPostExists(Long postId) {
        try {
            restClient.get()
                    .uri("/posts/{id}", postId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Post", postId);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("post-service", e);
        }
    }
}
