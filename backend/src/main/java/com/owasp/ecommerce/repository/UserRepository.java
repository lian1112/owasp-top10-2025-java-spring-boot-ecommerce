package com.owasp.ecommerce.repository;

import com.owasp.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = ?2 WHERE u.email = ?1")
    void updateFailedLoginAttempts(String email, int failedAttempts);

    @Modifying
    @Query("UPDATE User u SET u.accountNonLocked = ?2, u.lockTime = ?3 WHERE u.email = ?1")
    void lockUser(String email, boolean locked, java.time.LocalDateTime lockTime);
}
