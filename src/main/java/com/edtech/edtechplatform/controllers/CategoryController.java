package com.edtech.edtechplatform.controllers;

import com.edtech.edtechplatform.dtos.ApiResponseDto;
import com.edtech.edtechplatform.dtos.CategoryPageRequestDto;
import com.edtech.edtechplatform.dtos.CategoryPageResponseDto;
import com.edtech.edtechplatform.dtos.CategoryRequestDto;
import com.edtech.edtechplatform.entities.Category;
import com.edtech.edtechplatform.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<ApiResponseDto> createCategory(@RequestBody CategoryRequestDto category) {
        if (category.getName() == null || category.getName().isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponseDto(false, "All fields are required"));
        }
        categoryService.createCategory(category);
        return ResponseEntity.ok(new ApiResponseDto(true, "Category Created Successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto> showAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return ResponseEntity.ok(new ApiResponseDto(true, categories));
    }

    @PostMapping("/page-details")
    public ResponseEntity<ApiResponseDto> categoryPageDetails(
            @RequestBody CategoryPageRequestDto categoryPageRequestDto) {
        CategoryPageResponseDto response = categoryService
                .getCategoryPageDetails(categoryPageRequestDto.getCategoryId());
        return ResponseEntity.ok(new ApiResponseDto(true, response));
    }

}
