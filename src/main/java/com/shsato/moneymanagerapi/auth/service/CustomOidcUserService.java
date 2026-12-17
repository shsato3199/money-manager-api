package com.shsato.moneymanagerapi.auth.service;

import com.shsato.moneymanagerapi.user.service.UserService;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomOidcUserService
        implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final UserService userService;

    // Spring Securityが提供する標準のOIDCユーザー取得処理。
    private final OidcUserService oidcUserService = new OidcUserService();

    public CustomOidcUserService(UserService userService) {
        this.userService = userService;
    }

    // Google認証時にユーザー情報を取得・登録する。
    @Override
    public OidcUser loadUser(OidcUserRequest userRequest)
            throws OAuth2AuthenticationException {

        // Spring Securityの標準処理でOIDCユーザー情報を取得する。
        OidcUser oidcUser = oidcUserService.loadUser(userRequest);

        // Googleアカウントの識別子を取得する。
        String googleSub = oidcUser.getSubject();

        // メールアドレスを取得する。
        String email = oidcUser.getEmail();

        // 表示名を取得する。
        String displayName = oidcUser.getFullName();

        // Googleによるメールアドレスの確認状態をチェックする。
        if (!Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("email_not_verified"),
                    "メールアドレスが確認されていません。"
            );
        }

        try {
            // 家計簿アプリのユーザー情報を取得・登録・更新する。
            userService.findOrCreateUser(
                    googleSub,
                    email,
                    displayName
            );

        } catch (ResponseStatusException exception) {

            // ユーザー登録・取得処理で発生したエラーを
            // Spring Securityの認証エラーとして扱う。
            throw new OAuth2AuthenticationException(
                    new OAuth2Error("user_registration_failed"),
                    "ユーザー情報の取得または登録に失敗しました。",
                    exception
            );
        }

        // Spring Securityに認証済みユーザー情報を返却する。
        return oidcUser;
    }
}