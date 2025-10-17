package com.bank.BankingSystemApplication.service;

import com.bank.BankingSystemApplication.dto.AuthResponse;
import com.bank.BankingSystemApplication.dto.LoginRequest;
import com.bank.BankingSystemApplication.dto.RegisterRequest;
import com.bank.BankingSystemApplication.entity.User;
import com.bank.BankingSystemApplication.exception.ResourceAlreadyExistsException;
import com.bank.BankingSystemApplication.exception.ResourceNotFoundException;
import com.bank.BankingSystemApplication.repository.UserRepository;
import com.bank.BankingSystemApplication.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public User registerUser(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Email already registered");
        }
        
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new ResourceAlreadyExistsException("Phone number already registered");
        }
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getEmail(),
                encodedPassword,
                request.getFirstName(),
                request.getLastName(),
                request.getPhoneNumber(),
                request.getAddress(),
                User.UserRole.CUSTOMER
        );

        String VerificationCode = generateVerificationCode();

        user.setVerificationCode(VerificationCode);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(15));

        emailService.sendNotification(user.getEmail(), buildEmail(user.getFirstName(), VerificationCode));
        
        return userRepository.save(user);
    }

    public void verifyUser(String verificationCode) {
        User user = userRepository.findByVerificationCode(verificationCode)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResourceNotFoundException("Verification code has expired");
        }
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        user.setEnabled(true);
        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!user.isEnabled()) {
            throw new ResourceNotFoundException("User is not verified");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        String jwt =  jwtUtil.generateToken(user);
        return new AuthResponse(
                jwt,
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
        );
    }

    public void resendVerificationCode(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.isEnabled()) {
            throw new ResourceNotFoundException("Email has been verified. You can Log in");
        }

        String VerificationCode = generateVerificationCode();
        user.setVerificationCode(VerificationCode);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(30));
        emailService.sendNotification(user.getEmail(), buildEmail(user.getFirstName(), VerificationCode));
        userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public String generateVerificationCode() {
        SecureRandom secureRandom = new SecureRandom();
        int code = secureRandom.nextInt(900000) + 100000;
        return String.valueOf(code);
    }

    private String buildEmail(String name, String verificationCode) {
        // Basic structural styles for the body/wrapper
        String html = "<div style=\"font-family: Arial, sans-serif; font-size: 16px; color: #333333; background-color: #f7f7f7; padding: 20px;\">";

        // Main container table, centered, for better client compatibility
        html += "<table width=\"100%\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\"><tr><td align=\"center\">";

        // Content area (max-width for desktop)
        html += "<table width=\"100%\" style=\"max-width: 600px; background-color: #ffffff; border-radius: 8px; box-shadow: 0 4px 8px rgba(0,0,0,0.1); border-collapse: collapse;\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\">";

        // --- Header Section ---
        html += "<tr><td style=\"padding: 30px 30px 10px 30px; border-bottom: 1px solid #eeeeee;\">";
        html += "<h1 style=\"margin: 0; font-size: 24px; color: #1e88e5;\">Confirm Your Email</h1>"; // Blue accent color
        html += "</td></tr>";

        // --- Body Content ---
        html += "<tr><td style=\"padding: 30px;\">";

        // Greeting and main message
        html += "<p style=\"margin-top: 0; margin-bottom: 20px; line-height: 1.5;\">Hi <strong>" + name + "</strong>,</p>";
        html += "<p style=\"margin-bottom: 30px; line-height: 1.5;\">Thank you for registering. Please use the following code to complete your verification on our website or app:</p>";

        // --- Verification Code Block (The main UI element) ---
        html += "<table role=\"presentation\" border=\"0\" cellspacing=\"0\" cellpadding=\"0\" style=\"width: 100%;\"><tr><td align=\"center\" style=\"padding: 15px 0;\">";
        html += "<span style=\"font-size: 32px; font-weight: bold; letter-spacing: 5px; color: #ffffff; background-color: #1e88e5; padding: 15px 25px; display: inline-block; border-radius: 6px; box-shadow: 0 2px 4px rgba(0,0,0,0.1);\">" + verificationCode + "</span>";
        html += "</td></tr></table>";

        // Instructions and Expiry
        html += "<p style=\"margin-top: 30px; margin-bottom: 5px; font-size: 14px; color: #777777; text-align: center;\">This code is valid for <strong>15 minutes</strong>.</p>";

        // Closing
        html += "<p style=\"margin-top: 30px; line-height: 1.5;\">If you have any trouble, please contact our support team.</p>";
        html += "<p style=\"margin: 0; line-height: 1.5;\">Best regards,<br>The Team</p>";

        html += "</td></tr>"; // End Body Content

        // --- Footer Section (Optional) ---
        html += "<tr><td style=\"padding: 15px 30px; font-size: 12px; color: #aaaaaa; text-align: center; border-top: 1px solid #eeeeee;\">";
        html += "If you did not request this code, you can safely ignore this email.";
        html += "</td></tr>";

        html += "</table>"; // End Content Area

        html += "</td></tr></table>"; // End Main Container Table

        html += "</div>"; // End Body/Wrapper

        return html;
    }
}
