package com.shsato.moneymanagerapi.auth.service;

import com.shsato.moneymanagerapi.user.entity.User;
import com.shsato.moneymanagerapi.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // 現在ログインしているユーザーのOIDC認証情報を取得する。
    private OidcUser getCurrentOidcUser() {
        // Spring Securityが管理する認証情報を取得する。
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        // 認証情報が存在しない場合、または未認証の場合。
        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "ログインが必要です。"
            );
        }
        // 認証済みユーザー情報を取得する。
        // GoogleのOIDC認証情報であることを確認する。
        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "認証情報が不正です。"
            );
        }
        return oidcUser;
    }

    // 現在ログインしているユーザー情報を取得する。
    public User getCurrentUser() {
        // 現在ログインしているユーザーのOIDC認証情報を取得する。
        OidcUser oidcUser = getCurrentOidcUser();
        // Googleアカウントの識別子を取得する。
        String googleSub = oidcUser.getSubject();
        // Googleアカウントの識別子をチェックする。
        if (googleSub == null || googleSub.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "認証情報が不正です。"
            );
        }
        // Googleアカウントの識別子からユーザー情報を取得する。
        User user = userRepository
                .findByGoogleSub(googleSub)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "ユーザー情報が見つかりません。"
                ));
        // 無効化されたユーザーからのアクセスを拒否する。
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "このアカウントは無効化されています。"
            );
        }
        return user;
    }
    // 現在ログインしているユーザーのユーザーIDを取得する。
    public Long getCurrentUserId() {
        return getCurrentUser().getUserId();
    }
    // 現在ログインしているユーザーのプロフィール画像URLを取得する。
    public String getCurrentUserPictureUrl() {
        return getCurrentOidcUser().getPicture();
    }
}