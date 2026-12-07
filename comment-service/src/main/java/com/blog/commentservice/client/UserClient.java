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
 * Synchronous REST client for the User Service.
 */
@Component
public class UserClient {

    private final RestClient restClient;

    public UserClient(RestClient.Builder builder,
                      @Value("${services.user-service.url}") String userServiceUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        this.restClient = builder.baseUrl(userServiceUrl).requestFactory(requestFactory).build();
    }

    /** Calls GET /users/{id}. Throws 404 if the user does not exist, 503 if the service is down. */
    public void verifyUserExists(Long userId) {
        try {
            restClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("User", userId);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("user-service", e);
        }
    }
}
