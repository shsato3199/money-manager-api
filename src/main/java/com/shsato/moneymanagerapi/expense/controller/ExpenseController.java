package com.shsato.moneymanagerapi.expense.controller;

import com.shsato.moneymanagerapi.expense.dto.ExpenseResponse;
import com.shsato.moneymanagerapi.expense.dto.ExpenseRequest;

import com.shsato.moneymanagerapi.expense.service.ExpenseService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.shsato.moneymanagerapi.auth.service.CurrentUserService;

import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
// 変動費情報を取得・登録・更新・削除するAPIを提供するController。
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CurrentUserService currentUserService;
    
    public ExpenseController(ExpenseService expenseService,CurrentUserService currentUserService) {
        this.expenseService = expenseService;
        this.currentUserService = currentUserService;
    }

    // ログインユーザーの指定年月の変動費支出一覧を取得する。
    @GetMapping
    public List<ExpenseResponse> getExpenses(
            @RequestParam int year,
            @RequestParam int month) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();
        return expenseService.getVariableExpenses(userId, year, month);
    }

    // ログインユーザーの変動費を登録する。
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createExpense(
            @RequestBody ExpenseRequest request) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();
        expenseService.createVariableExpense(userId, request);
    }

    // ログインユーザーの指定した変動費を更新する。
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateExpense(
            @PathVariable Long id,
            @RequestBody ExpenseRequest request) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();
        expenseService.updateVariableExpense(userId, id, request);
    }

    // ログインユーザーの指定した変動費を削除する。
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long id) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();
        expenseService.deleteVariableExpense(userId, id);
    }
}