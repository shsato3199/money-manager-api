package com.shsato.moneymanagerapi.category.controller;

import com.shsato.moneymanagerapi.category.dto.CategoryRequest;
import com.shsato.moneymanagerapi.category.dto.CategoryResponse;
import com.shsato.moneymanagerapi.category.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.shsato.moneymanagerapi.auth.service.CurrentUserService;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;

    public CategoryController(CategoryService categoryService,CurrentUserService currentUserService) {
        this.categoryService = categoryService;
        this.currentUserService = currentUserService;
    }

    // カテゴリ一覧取得
    @GetMapping
    public List<CategoryResponse> getCategories() {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return categoryService.getCategories(userId);
    }

    // カテゴリ登録
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@RequestBody CategoryRequest request) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return categoryService.createCategory(userId, request);
    }

    // カテゴリ更新
    @PutMapping("/{id}")
    public CategoryResponse updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryRequest request
    ) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return categoryService.updateCategory(userId, id, request);
    }

    // カテゴリ論理削除
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        categoryService.deleteCategory(userId, id);
    }
}