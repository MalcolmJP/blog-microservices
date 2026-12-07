package com.blog.userservice.service;

import com.blog.userservice.dto.UserDTO;
import com.blog.userservice.entity.User;
import com.blog.userservice.event.UserEventPublisher;
import com.blog.userservice.exception.DuplicateResourceException;
import com.blog.userservice.exception.ResourceNotFoundException;
import com.blog.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for users. Other services call GET /users/{id} to validate users,
 * and are told about deleted users through the "user.deleted" event.
 */
@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserEventPublisher eventPublisher;

    public UserService(UserRepository userRepository, UserEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public UserDTO createUser(UserDTO dto) {
        String username = dto.username().trim();
        String email = dto.email().trim().toLowerCase();

        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email '" + email + "' is already registered");
        }

        User user = new User(username, email, dto.bio());
        return toDTO(userRepository.save(user));
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream().map(this::toDTO).toList();
    }

    public UserDTO getUserById(Long id) {
        return toDTO(findUser(id));
    }

    @Transactional
    public UserDTO updateUser(Long id, UserDTO dto) {
        User user = findUser(id);
        String username = dto.username().trim();
        String email = dto.email().trim().toLowerCase();

        if (!user.getUsername().equals(username) && userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken");
        }
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email '" + email + "' is already registered");
        }

        user.setUsername(username);
        user.setEmail(email);
        user.setBio(dto.bio());
        return toDTO(userRepository.save(user));
    }

    /**
     * Deletes the user and publishes "user.deleted".
     * PostService then deletes the user's posts and CommentService deletes the user's comments.
     */
    @Transactional
    public void deleteUser(Long id) {
        User user = findUser(id);
        userRepository.delete(user);
        eventPublisher.publishUserDeleted(id);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getBio(),
                user.getCreatedAt()
        );
    }
}
