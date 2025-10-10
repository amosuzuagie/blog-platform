package com.mstra.blog.services;

import com.mstra.blog.domain.entities.User;

import java.util.UUID;

public interface UserService {
    User getUserById(UUID id);
}
