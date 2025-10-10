package com.mstra.blog.controllers;

import com.mstra.blog.domain.CreatePostRequest;
import com.mstra.blog.domain.UpdatePostRequest;
import com.mstra.blog.domain.dtos.CreatePostRequestDto;
import com.mstra.blog.domain.dtos.PostDto;
import com.mstra.blog.domain.dtos.UpdatePostRequestDto;
import com.mstra.blog.domain.entities.Post;
import com.mstra.blog.domain.entities.User;
import com.mstra.blog.mapper.PostMapper;
import com.mstra.blog.services.PostService;
import com.mstra.blog.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;
    private final PostMapper postMapper;
    private final UserService userService;
    
    @GetMapping
    public ResponseEntity<List<PostDto>> getAllPosts(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID tagId
    ) {
        List<Post> posts = postService.getAllPost(categoryId,tagId);
        List<PostDto> postDto = posts.stream().map(postMapper::toPostDto).toList();
        return ResponseEntity.ok(postDto);
    }

    @GetMapping("/drafts")
    public ResponseEntity<List<PostDto>> getDrafts(@RequestAttribute UUID userId) {
        System.out.println("GET USER ID: " + userId);
        User loggedUser = userService.getUserById(userId);
        List<Post> draftPost = postService.getDraftPosts(loggedUser);
        List<PostDto> postDto = draftPost.stream().map(postMapper::toPostDto).toList();
        return ResponseEntity.ok(postDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostDto> getPostById(@PathVariable UUID id) {
        Post post = postService.getPost(id);
        return ResponseEntity.ok(postMapper.toPostDto(post));
    }

    @PostMapping
    public ResponseEntity<PostDto> createPost(
            @RequestBody @Valid CreatePostRequestDto requestDto, @RequestAttribute UUID userId
    ) {
        System.out.println("POST USER ID: " + userId);
        User loggedInUser = userService.getUserById(userId);
        CreatePostRequest request = postMapper.toCreatePostRequest(requestDto);
        Post post = postService.createPost(loggedInUser, request);

        return new ResponseEntity<>(postMapper.toPostDto(post), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PostDto> updatePost(@PathVariable UUID id, @RequestBody @Valid UpdatePostRequestDto requestDto) {
        UpdatePostRequest request = postMapper.toUpdatePostRequest(requestDto);
        Post post = postService.updatePost(id, request);

        PostDto postDto = postMapper.toPostDto(post);
        System.out.println("Post: " + post);
        System.out.println("Post DTO: " +postDto);
        return new ResponseEntity<>(postDto, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable UUID id) {
        postService.deletePost(id);
        return ResponseEntity.noContent().build();
    }
}
