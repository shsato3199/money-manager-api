package com.shsato.moneymanagerapi.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

// アプリの公開モードに応じた利用許可判定を行うService。
@Service
public class AccessPolicyService {

    // アプリの公開モード。
    private enum AccessMode {
        RESTRICTED,
        PUBLIC
    }

    private final AccessMode accessMode;
    private final Set<String> allowedEmails;

    public AccessPolicyService(
            @Value("${app.access-mode}") String accessMode,
            @Value("${app.allowed-emails}") String allowedEmails
    ) {
        // 公開モードを取得する。
        this.accessMode = AccessMode.valueOf(
                accessMode.trim().toUpperCase(Locale.ROOT)
        );

        // 許可メールアドレスをカンマ区切りで取得する。
        this.allowedEmails = Arrays.stream(allowedEmails.split(","))
                .map(email -> email.trim().toLowerCase(Locale.ROOT))
                .filter(email -> !email.isBlank())
                .collect(Collectors.toUnmodifiableSet());
    }

    // Google認証情報をもとにアプリの利用許可を判定する。
    public boolean isAccessAllowed(OidcUser oidcUser) {

        // Google認証情報が存在しない場合は利用を拒否する。
        if (oidcUser == null) {
            return false;
        }

        // メールアドレスを取得する。
        String email = oidcUser.getEmail();

        // メールアドレスが取得できない場合は利用を拒否する。
        if (email == null || email.isBlank()) {
            return false;
        }

        // Google側でメールアドレスが確認されていない場合は利用を拒否する。
        if (!Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            return false;
        }

        // 一般公開の場合はメールアドレスによる利用制限を行わない。
        if (accessMode == AccessMode.PUBLIC) {
            return true;
        }

        // 限定公開の場合は許可メールアドレスに含まれているか確認する。
        return allowedEmails.contains(
                email.trim().toLowerCase(Locale.ROOT)
        );
    }
}