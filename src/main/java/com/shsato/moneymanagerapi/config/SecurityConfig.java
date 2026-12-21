package com.shsato.moneymanagerapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.shsato.moneymanagerapi.auth.service.CustomOidcUserService;
import org.springframework.beans.factory.annotation.Value;

import jakarta.servlet.DispatcherType;

import java.util.List;

@Configuration
public class SecurityConfig {

    // フロントエンドの接続先URLを取得する。
    @Value("${app.frontend-url}")
    private String frontendUrl;

    // Spring Securityの基本設定。
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CustomOidcUserService customOidcUserService
    ) throws Exception {

        http
                // CORS設定を有効にする。
                .cors(Customizer.withDefaults())

                // NuxtなどのSPAからPOST・PUT・DELETEするためのCSRF設定。
                // CSRFトークンをCookieへ保存し、
                // フロントからX-XSRF-TOKENヘッダーで送信できるようにする。
                .csrf(csrf -> csrf.spa())

                // URLごとのアクセス権限を設定する。
                .authorizeHttpRequests(auth -> auth

                        // Spring Bootのエラー処理への内部転送は認証不要にする。
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        // Google認証に必要なURLへのアクセスを許可する。
                        .requestMatchers(
                                "/login",
                                "/oauth2/authorization/google",
                                "/login/oauth2/code/google"
                        ).permitAll()

                        // 現在日付取得APIは認証必須とする。
                        .requestMatchers("/api/current-date").authenticated()
                        // ログインユーザー情報取得APIは認証必須とする。
                        .requestMatchers("/api/auth/me").authenticated()
                        // ユーザー分離・所有者チェックの確認後に家計簿APIへのアクセスを許可する。
                        //.requestMatchers("/api/**").denyAll()
                        // 認証済みユーザーに家計簿APIへのアクセスを許可する。
                        .requestMatchers("/api/**").authenticated()
                        // その他のアクセスも認証必須とする。
                        .anyRequest().authenticated()
                )

                // 未認証状態でAPIにアクセスした場合は、
                // ログイン画面へリダイレクトせず401を返却する。
                .exceptionHandling(exception -> exception
                        .defaultAuthenticationEntryPointFor(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                                PathPatternRequestMatcher.withDefaults()
                                        .matcher("/api/**")
                        )
                )

                // Google OAuth2ログインを有効にする。
                .oauth2Login(oauth2 -> oauth2
                        // Google認証時に独自のユーザー情報取得・登録処理を実行する。
                        .userInfoEndpoint(userInfo -> userInfo
                                .oidcUserService(customOidcUserService)
                        )
                        // Googleログイン成功後はNuxtのホーム画面へ遷移する。
                        .defaultSuccessUrl(frontendUrl + "/", true)
                )

                // ログアウト処理を設定する。
                .logout(logout -> logout
                        // ログアウトAPIのURLを設定する。
                        .logoutUrl("/api/auth/logout")
                        // HTTP Sessionを無効化する。
                        .invalidateHttpSession(true)
                        // Spring Securityが管理する認証情報をクリアする。
                        .clearAuthentication(true)
                        // ブラウザのSession Cookieを削除する。
                        .deleteCookies("JSESSIONID")
                        // ログアウト成功時は204 No Contentを返却する。
                        .logoutSuccessHandler(
                                new HttpStatusReturningLogoutSuccessHandler(
                                        HttpStatus.NO_CONTENT
                                )
                        )
                );

        return http.build();
    }

    // NuxtからSpring Bootへの通信を許可するCORS設定。
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // Nuxtからのアクセスを許可する。
        configuration.setAllowedOrigins(List.of(frontendUrl));

        // APIで使用するHTTPメソッドを許可する。
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        // リクエストヘッダーを許可する。
        configuration.setAllowedHeaders(List.of("*"));

        // Session Cookieを送受信できるようにする。
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        // すべてのパスに上記CORS設定を適用する。
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}