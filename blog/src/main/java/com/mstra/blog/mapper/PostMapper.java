package com.mstra.blog.mapper;

import com.mstra.blog.domain.CreatePostRequest;
import com.mstra.blog.domain.UpdatePostRequest;
import com.mstra.blog.domain.dtos.CreatePostRequestDto;
import com.mstra.blog.domain.dtos.PostDto;
import com.mstra.blog.domain.dtos.UpdatePostRequestDto;
import com.mstra.blog.domain.entities.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PostMapper {
    @Mapping(target = "author", source = "author")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "tags", source = "tags")
    PostDto toPostDto(Post post);

    CreatePostRequest toCreatePostRequest(CreatePostRequestDto dto);

    UpdatePostRequest toUpdatePostRequest(UpdatePostRequestDto dto);
}
