package com.bank.BankingSystemApplication.controller;


import com.bank.BankingSystemApplication.dto.AuthResponse;
import com.bank.BankingSystemApplication.dto.LoginRequest;
import com.bank.BankingSystemApplication.dto.RegisterRequest;
import com.bank.BankingSystemApplication.entity.User;
import com.bank.BankingSystemApplication.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;


    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest request) {
        User registeredUser = userService.registerUser(request);
        return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam("verificationCode") String verificationCode) {
        userService.verifyUser(verificationCode);
        return ResponseEntity.ok("Verification code has been verified successfully.");
    }

    @PostMapping("/resend")
    public ResponseEntity<String> resend(@RequestParam("email") String email) {
        userService.resendVerificationCode(email);
        return ResponseEntity.ok("Verification code has been resent successfully.");
    }
}
