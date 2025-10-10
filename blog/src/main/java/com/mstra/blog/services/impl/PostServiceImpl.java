package com.mstra.blog.services.impl;

import com.mstra.blog.domain.CreatePostRequest;
import com.mstra.blog.domain.PostStatus;
import com.mstra.blog.domain.UpdatePostRequest;
import com.mstra.blog.domain.entities.Category;
import com.mstra.blog.domain.entities.Post;
import com.mstra.blog.domain.entities.Tag;
import com.mstra.blog.domain.entities.User;
import com.mstra.blog.repositories.PostRepository;
import com.mstra.blog.services.CategoryService;
import com.mstra.blog.services.PostService;
import com.mstra.blog.services.TagService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final TagService tagService;
    private final PostRepository postRepository;
    private final CategoryService categoryService;

    private static final int WORD_PAR_MINUTE = 200;

    @Override
    @Transactional(readOnly = true)
    public List<Post> getAllPost(UUID categoryId, UUID tagId) {
        if (categoryId != null && tagId != null) {
            Category category = categoryService.getCategoryById(categoryId);
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndCategoryAndTagsContaining(
                    PostStatus.PUBLISHED, category, tag
            );
        }

        if (categoryId != null) {
            Category category = categoryService.getCategoryById(categoryId);
            return postRepository.findAllByStatusAndCategory(PostStatus.PUBLISHED, category);
        }

        if (tagId != null) {
            Tag tag = tagService.getTagById(tagId);
            return postRepository.findAllByStatusAndTagsContaining(PostStatus.PUBLISHED, tag);
        }

        return postRepository.findAllByStatus(PostStatus.PUBLISHED);
    }

    @Override
    public List<Post> getDraftPosts(User user) {
        return postRepository.findAllByAuthorAndStatus(user, PostStatus.DRAFT);
    }

    @Override
    public Post getPost(UUID postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Post with ID '%s' does not exist", postId)));
    }

    @Override
    @Transactional
    public Post createPost(User user, CreatePostRequest request) {
        Post newPost = new Post();
        newPost.setTitle(request.getTitle());
        newPost.setContent(request.getContent());
        newPost.setStatus(request.getStatus());
        newPost.setAuthor(user);
        newPost.setReadingTime(calculateReadingTime(request.getContent()));

        Category category = categoryService.getCategoryById(request.getCategoryId());
        newPost.setCategory(category);

        List<Tag> tags = tagService.getTagByIds(request.getTagIds());
        newPost.setTags(new HashSet<>(tags));

        return postRepository.save(newPost);
    }

    @Override
    @Transactional
    public Post updatePost(UUID postId, UpdatePostRequest request) {
        Post existingPost = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Post with ID '%s' does not exist", postId)));

        existingPost.setTitle(request.getTitle());
        String content = request.getContent();
        existingPost.setContent(content);
        existingPost.setStatus(request.getStatus());
        existingPost.setReadingTime(calculateReadingTime(content));

        UUID updateRequestCategoryId = request.getCategoryId();
        if (!existingPost.getCategory().getId().equals(updateRequestCategoryId)) {
            Category newCategory = categoryService.getCategoryById(updateRequestCategoryId);
            existingPost.setCategory(newCategory);
        }

        Set<UUID> existingTagIds = existingPost.getTags().stream().map(Tag::getId).collect(Collectors.toSet());
        Set<UUID> updatedRequestTagIds = request.getTagIds();
        if (!existingTagIds.equals(updatedRequestTagIds)) {
            List<Tag> newTags = tagService.getTagByIds(updatedRequestTagIds);
            existingPost.setTags(new HashSet<>(newTags));
        }

        return postRepository.save(existingPost);
    }

    @Override
    public void deletePost(UUID id) {
        postRepository.delete(getPost(id));
    }

    private Integer calculateReadingTime(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }

        int wordCount = content.trim().split("\\s+").length;
        return (int) Math.ceil((double) wordCount / WORD_PAR_MINUTE);
    }
}
