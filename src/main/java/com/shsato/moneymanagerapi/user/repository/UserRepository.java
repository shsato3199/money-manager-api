package com.shsato.moneymanagerapi.user.repository;

import com.shsato.moneymanagerapi.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    // Googleアカウントの識別子からユーザー情報を取得する。
    Optional<User> findByGoogleSub(String googleSub);
}