package com.bank.BankingSystemApplication.repository;

import com.bank.BankingSystemApplication.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    Optional<User> findByVerificationCode(String verificationCode);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}
