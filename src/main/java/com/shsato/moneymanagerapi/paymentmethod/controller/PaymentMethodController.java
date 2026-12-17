package com.shsato.moneymanagerapi.paymentmethod.controller;

import com.shsato.moneymanagerapi.paymentmethod.dto.PaymentMethodRequest;
import com.shsato.moneymanagerapi.paymentmethod.dto.PaymentMethodResponse;
import com.shsato.moneymanagerapi.paymentmethod.service.PaymentMethodService;
import com.shsato.moneymanagerapi.auth.service.CurrentUserService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;
    private final CurrentUserService currentUserService;

    public PaymentMethodController(PaymentMethodService paymentMethodService,CurrentUserService currentUserService) {
        this.paymentMethodService = paymentMethodService;
        this.currentUserService = currentUserService;
    }

    // 支払元一覧取得。
    @GetMapping
    public List<PaymentMethodResponse> getPaymentMethods() {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return paymentMethodService.getPaymentMethods(userId);
    }

    // 支払元登録。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createPaymentMethod(@RequestBody PaymentMethodRequest request) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        paymentMethodService.createPaymentMethod(userId, request);
    }

    // 支払元更新。
    @PutMapping("/{id}")
    public PaymentMethodResponse updatePaymentMethod(
            @PathVariable Long id,
            @RequestBody PaymentMethodRequest request
    ) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return paymentMethodService.updatePaymentMethod(userId, id, request);
    }

    // 支払元論理削除。
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePaymentMethod(@PathVariable Long id) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        paymentMethodService.deletePaymentMethod(userId, id);
    }
}