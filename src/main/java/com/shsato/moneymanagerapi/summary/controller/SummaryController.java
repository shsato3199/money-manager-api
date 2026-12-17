package com.shsato.moneymanagerapi.summary.controller;

import com.shsato.moneymanagerapi.summary.dto.CategorySummaryResponse;
import com.shsato.moneymanagerapi.summary.dto.MonthlySummaryResponse;
import com.shsato.moneymanagerapi.summary.dto.PaymentSummaryResponse;
import com.shsato.moneymanagerapi.summary.service.SummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.shsato.moneymanagerapi.auth.service.CurrentUserService;

import java.util.List;

@RestController
@RequestMapping("/api/summary")
// 支出集計情報を取得するAPIを提供するController。
public class SummaryController {

    private final SummaryService summaryService;
    private final CurrentUserService currentUserService;

    public SummaryController(SummaryService summaryService,CurrentUserService currentUserService) {
        this.summaryService = summaryService;
        this.currentUserService = currentUserService;
    }

    // ログインユーザーの指定年月の固定費合計・変動費合計・総支出を取得する。
    @GetMapping("/monthly")
    public MonthlySummaryResponse getMonthlySummary(
            @RequestParam int year,
            @RequestParam int month) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return summaryService.getMonthlySummary(userId, year, month);
    }

    // ログインユーザーの指定年月のカテゴリ別支出集計を取得する。
    @GetMapping("/categories")
    public List<CategorySummaryResponse> getCategorySummary(
            @RequestParam int year,
            @RequestParam int month) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return summaryService.getCategorySummary(userId, year, month);
    }

    // ログインユーザーの指定年月の支払元別支出集計を取得する。
    @GetMapping("/payment-methods")
    public List<PaymentSummaryResponse> getPaymentSummary(
            @RequestParam int year,
            @RequestParam int month) {

        // Googleログイン後のユーザーIDを使用する。
        Long userId = currentUserService.getCurrentUserId();

        return summaryService.getPaymentSummary(userId, year, month);
    }
}