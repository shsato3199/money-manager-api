package com.shsato.moneymanagerapi.fixedexpense.controller;

import com.shsato.moneymanagerapi.fixedexpense.dto.FixedExpenseRequest;
import com.shsato.moneymanagerapi.fixedexpense.dto.FixedExpenseResponse;
import com.shsato.moneymanagerapi.fixedexpense.dto.FixedExpenseTemplateResponse;
import com.shsato.moneymanagerapi.fixedexpense.service.FixedExpenseService;
import com.shsato.moneymanagerapi.auth.service.CurrentUserService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fixed-expenses")
// 固定費情報を取得・登録・更新・削除するAPIを提供するController。
public class FixedExpenseController {

    private final FixedExpenseService fixedExpenseService;
    private final CurrentUserService currentUserService;

    public FixedExpenseController(FixedExpenseService fixedExpenseService,CurrentUserService currentUserService) {
        this.fixedExpenseService = fixedExpenseService;
        this.currentUserService = currentUserService;
    }

    // ログインユーザーの指定年月の固定費支出一覧を取得する。
    @GetMapping
    public List<FixedExpenseResponse> getFixedExpenses(
            @RequestParam int year,
            @RequestParam int month) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return fixedExpenseService.getFixedExpenses(userId, year, month);
    }
    // 固定費設定一覧取得。
    @GetMapping("/templates")
    public List<FixedExpenseTemplateResponse> getFixedExpenseTemplates() {

        Long userId = currentUserService.getCurrentUserId();

        return fixedExpenseService.getFixedExpenseTemplates(userId);
    }
    // ログインユーザーの固定費設定を登録する。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createFixedExpense(
            @RequestBody FixedExpenseRequest request) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        fixedExpenseService.createFixedExpense(userId, request);
    }
    // ログインユーザーの固定費設定を更新する。
    @PutMapping("/templates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateFixedExpenseTemplate(
            @PathVariable Long id,
            @RequestBody FixedExpenseRequest request) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        fixedExpenseService.updateFixedExpenseTemplate(
                userId,
                id,
                request
        );
    }

    // ログインユーザーの固定費設定を論理削除する。
    @DeleteMapping("/templates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFixedExpenseTemplate(
            @PathVariable Long id) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        fixedExpenseService.deleteFixedExpenseTemplate(
                userId,
                id
        );
    }
    // 固定費の未生成月分を自動生成する。
    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void generateFixedExpenses() {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        // 固定費の自動生成処理を実行する。
        fixedExpenseService.generateFixedExpenses(userId);
    }
}