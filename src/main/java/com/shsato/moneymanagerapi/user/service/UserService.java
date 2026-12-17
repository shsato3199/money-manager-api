package com.shsato.moneymanagerapi.user.service;

import com.shsato.moneymanagerapi.user.entity.User;
import com.shsato.moneymanagerapi.user.repository.UserRepository;
import com.shsato.moneymanagerapi.category.dto.CategoryRequest;
import com.shsato.moneymanagerapi.category.service.CategoryService;
import com.shsato.moneymanagerapi.paymentmethod.dto.PaymentMethodRequest;
import com.shsato.moneymanagerapi.paymentmethod.service.PaymentMethodService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CategoryService categoryService;
    private final PaymentMethodService paymentMethodService;

    public UserService(
            UserRepository userRepository,
            CategoryService categoryService,
            PaymentMethodService paymentMethodService
    ) {
        this.userRepository = userRepository;
        this.categoryService = categoryService;
        this.paymentMethodService = paymentMethodService;
    }

    // Google認証済みユーザーの取得・登録・更新を行う。
    @Transactional
    public User findOrCreateUser(
            String googleSub,
            String email,
            String displayName
    ) {

        // Googleアカウントの識別子をチェックする。
        if (googleSub == null
                || googleSub.isBlank()
                || googleSub.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Googleアカウントの識別子が不正です。"
            );
        }

        // メールアドレスをチェックする。
        if (email == null
                || email.isBlank()
                || email.length() > 255) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "メールアドレスが不正です。"
            );
        }

        // 表示名が100文字を超える場合は切り詰める。
        if (displayName != null
                && displayName.codePointCount(0, displayName.length()) > 100) {
            displayName = displayName.substring(
                    0,
                    displayName.offsetByCodePoints(0, 100)
            );
        }

        // Googleアカウントの識別子から既存ユーザーを検索する。
        User user = userRepository
                .findByGoogleSub(googleSub)
                .orElse(null);

        // 既存ユーザーの場合。
        if (user != null) {

            // 無効化されたユーザーはログインできない。
            if (!Boolean.TRUE.equals(user.getIsActive())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "このアカウントは無効化されています。"
                );
            }

            // Googleアカウントの情報に変更がある場合のみ更新する。
            if (!Objects.equals(user.getEmail(), email)
                    || !Objects.equals(user.getDisplayName(), displayName)) {

                user.setEmail(email);
                user.setDisplayName(displayName);
                user.setUpdatedAt(OffsetDateTime.now());

                userRepository.save(user);
            }

            return user;
        }

        // 初回ログインの場合。
        OffsetDateTime now = OffsetDateTime.now();

        User newUser = new User();

        newUser.setGoogleSub(googleSub);
        newUser.setEmail(email);
        newUser.setDisplayName(displayName);
        newUser.setIsActive(true);
        newUser.setCreatedAt(now);
        newUser.setUpdatedAt(now);

        // ユーザー情報を登録する。
        User savedUser = userRepository.save(newUser);

        // 登録されたユーザーIDを取得する。
        Long userId = savedUser.getUserId();

        // 初期カテゴリを登録する。
        createInitialCategories(userId);

        // 初期支払元を登録する。
        createInitialPaymentMethods(userId);

        return savedUser;
    }

    // 初回ログイン時の初期カテゴリを登録する。
    private void createInitialCategories(Long userId) {

        List<String> categoryNames = List.of(
                "食費",
                "日用品",
                "住居費",
                "水道光熱費",
                "通信費",
                "交通費",
                "医療費",
                "娯楽費",
                "その他"
        );

        for (String categoryName : categoryNames) {

            categoryService.createCategory(
                    userId,
                    new CategoryRequest(categoryName, null)
            );
        }
    }

    // 初回ログイン時の初期支払元を登録する。
    private void createInitialPaymentMethods(Long userId) {

        paymentMethodService.createPaymentMethod(
                userId,
                new PaymentMethodRequest(
                        "現金",
                        "CASH",
                        null
                )
        );
    }
}