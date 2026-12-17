package com.shsato.moneymanagerapi.auth.dto;

// ログインユーザー情報取得APIのレスポンス。
public record CurrentUserResponse(
        Long userId,
        String email,
        String displayName,
        String pictureUrl
) {
}