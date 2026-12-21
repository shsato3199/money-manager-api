package com.shsato.moneymanagerapi.common.service;

import com.shsato.moneymanagerapi.category.repository.CategoryRepository;
import com.shsato.moneymanagerapi.paymentmethod.repository.PaymentMethodRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ExpenseMasterValidationService {

    private final CategoryRepository categoryRepository;
    private final PaymentMethodRepository paymentMethodRepository;

    public ExpenseMasterValidationService(
            CategoryRepository categoryRepository,
            PaymentMethodRepository paymentMethodRepository) {
        this.categoryRepository = categoryRepository;
        this.paymentMethodRepository = paymentMethodRepository;
    }

    // ログインユーザー自身の有効なカテゴリ・支払元であることを確認する。
    public void validate(Long userId, Long categoryId, Long paymentMethodId) {

        // カテゴリ・支払元の必須チェック。
        if (categoryId == null || paymentMethodId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "カテゴリまたは支払元が未指定です。"
            );
        }

        // カテゴリの所有者・有効状態チェック。
        if (categoryRepository
                .findByCategoryIdAndUserIdAndIsActiveTrue(categoryId, userId)
                .isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "指定されたカテゴリは利用できません。"
            );
        }

        // 支払元の所有者・有効状態チェック。
        if (paymentMethodRepository
                .findByIdAndUserIdAndActiveTrue(paymentMethodId, userId)
                .isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "指定された支払元は利用できません。"
            );
        }
    }
}