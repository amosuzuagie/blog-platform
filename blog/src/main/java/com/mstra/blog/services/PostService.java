package com.mstra.blog.services;


import com.mstra.blog.domain.CreatePostRequest;
import com.mstra.blog.domain.UpdatePostRequest;
import com.mstra.blog.domain.entities.Post;
import com.mstra.blog.domain.entities.User;

import java.util.List;
import java.util.UUID;

public interface PostService {
    List<Post> getAllPost(UUID categoryId, UUID tagId);
    List<Post> getDraftPosts(User user);
    Post getPost(UUID postId);
    Post createPost(User user, CreatePostRequest request);
    Post updatePost(UUID postId, UpdatePostRequest request);
    void deletePost(UUID id);
}
