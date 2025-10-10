package com.mstra.blog.services.impl;

import com.mstra.blog.domain.entities.User;
import com.mstra.blog.repositories.UserRepository;
import com.mstra.blog.services.UserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public User getUserById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("User with ID '%s' does not exist", id)));
    }
}
