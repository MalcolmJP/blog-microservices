package com.blog.postservice.client;

import com.blog.postservice.dto.UserDTO;
import com.blog.postservice.exception.ResourceNotFoundException;
import com.blog.postservice.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;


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

    /** GET /users/{id} on the User Service. Throws 404 if the user does not exist. */
    public UserDTO getUserById(Long userId) {
        try {
            return restClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .body(UserDTO.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("User", userId);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("user-service", e);
        }
    }
}
