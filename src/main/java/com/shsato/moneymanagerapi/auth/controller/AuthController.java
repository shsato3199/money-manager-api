package com.shsato.moneymanagerapi.auth.controller;

import com.shsato.moneymanagerapi.auth.dto.CurrentUserResponse;
import com.shsato.moneymanagerapi.auth.service.CurrentUserService;
import com.shsato.moneymanagerapi.user.entity.User;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
// 認証関連のAPIを提供するController。
public class AuthController {

    private final CurrentUserService currentUserService;

    public AuthController(CurrentUserService currentUserService) {
        this.currentUserService = currentUserService;
    }

    // 現在ログインしているユーザー情報を取得する。
    @GetMapping("/me")
    public CurrentUserResponse getCurrentUser() {

        // 現在ログインしているユーザー情報を取得する。
        User user = currentUserService.getCurrentUser();

        // プロフィール画像URLを取得する。
        String pictureUrl = currentUserService.getCurrentUserPictureUrl();

        // ユーザー情報をレスポンスDTOに詰め替えて返却する。
        return new CurrentUserResponse(
                user.getUserId(),
                user.getEmail(),
                user.getDisplayName(),
                pictureUrl
        );
    }
}