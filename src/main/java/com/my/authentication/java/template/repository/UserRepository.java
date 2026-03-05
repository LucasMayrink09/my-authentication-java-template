package com.my.authentication.java.template.repository;

import org.apache.catalina.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<User> findByEmailVerificationTokenLookup(String lookup);
    Optional<User> findByPasswordResetTokenLookup(String lookup);
}
