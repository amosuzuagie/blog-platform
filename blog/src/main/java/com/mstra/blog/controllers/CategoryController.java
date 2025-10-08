package com.mstra.blog.controllers;

import com.mstra.blog.domain.dtos.CategoryDto;
import com.mstra.blog.domain.dtos.CreateCategoryRequest;
import com.mstra.blog.domain.entities.Category;
import com.mstra.blog.mapper.CategoryMapper;
import com.mstra.blog.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> listCategories() {
        List<CategoryDto> categories = categoryService.listCategories()
                .stream().map(categoryMapper::toCategoryDto)
                .toList();

        return ResponseEntity.ok(categories);
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory (
            @RequestBody @Valid CreateCategoryRequest request
    ) {
        Category categoryToCreate = categoryMapper.toCategoryEntity(request);
        Category category = categoryService.createCategory(categoryToCreate);
        return new ResponseEntity<>(categoryMapper.toCategoryDto(category), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
