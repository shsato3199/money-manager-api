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
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.shsato.moneymanagerapi.auth.service.CustomOidcUserService;
import com.shsato.moneymanagerapi.auth.service.AccessPolicyService;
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
            CustomOidcUserService customOidcUserService,
            AccessPolicyService accessPolicyService
    ) throws Exception {

        http
                // CORS設定を有効にする。
                .cors(Customizer.withDefaults())
                // NuxtなどのSPAからPOST・PUT・DELETEするためのCSRF設定。
                // CSRFトークンをCookieへ保存し、フロントからX-XSRF-TOKENヘッダーで送信できるようにする。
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
                        // 認証済みかつアプリの利用が許可されているユーザーにAPIへのアクセスを許可する。
                        .requestMatchers("/api/**").access((authentication, context) -> {
                            // Spring Securityが管理する認証情報を取得する。
                            var authInfo = authentication.get();
                            // 未認証の場合はアクセスを拒否する。
                            if (authInfo == null || !authInfo.isAuthenticated()) {
                                return new AuthorizationDecision(false);
                            }
                            // GoogleのOIDC認証情報であることを確認する。
                            if (!(authInfo.getPrincipal() instanceof OidcUser oidcUser)) {
                                return new AuthorizationDecision(false);
                            }
                            // アプリの公開モードに応じて利用許可を判定する。
                            return new AuthorizationDecision(
                                    accessPolicyService.isAccessAllowed(oidcUser)
                            );
                        })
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
                        // ログイン失敗時はNuxtのログイン画面へ遷移する。
                        .failureHandler((request, response, exception) -> {
                            // デフォルトのエラー識別子を設定する。
                            String errorCode = "login_failed";
                            // アプリの利用許可チェックによるエラーか判定する。
                            if (exception instanceof OAuth2AuthenticationException oauth2Exception
                                    && "access_not_allowed".equals(
                                    oauth2Exception.getError().getErrorCode()
                            )) {
                                errorCode = "access_not_allowed";
                            }
                            // エラー識別子を付与してNuxtのログイン画面へ遷移する。
                            response.sendRedirect(
                                    frontendUrl + "/login?error=" + errorCode
                            );
                        })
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