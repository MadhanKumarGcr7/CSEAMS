package com.cseams.service;

import com.cseams.model.User;
import com.cseams.repository.UserRepository;
import com.cseams.security.JwtTokenProvider;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Autowired
    private AuditService auditService;

    @Value("${app.security.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${app.security.lock-duration-minutes:15}")
    private int lockDurationMinutes;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${server.port:8080}")
    private String serverPort;

    public String authenticateUser(String usernameOrEmail, String password) {
        Optional<User> userOpt = usernameOrEmail.contains("@") 
                ? userRepository.findByEmail(usernameOrEmail)
                : userRepository.findByUsername(usernameOrEmail);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid username or password");
        }

        User user = userOpt.get();

        if (!user.isActive()) {
            throw new RuntimeException("Account is inactive. Please contact admin.");
        }

        // Check if account is locked
        if (user.getLockedUntil() != null) {
            if (user.getLockedUntil().isAfter(LocalDateTime.now())) {
                throw new RuntimeException("Account is locked until " + user.getLockedUntil());
            } else {
                // Lock expired
                user.setFailedAttempts(0);
                user.setLockedUntil(null);
                userRepository.save(user);
            }
        }

        if (passwordEncoder.matches(password, user.getPasswordHash())) {
            // Successful login
            user.setFailedAttempts(0);
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);

            auditService.logWithUser(user, "User Login", "User", user.getUserId(), "User logged in successfully");

            return jwtTokenProvider.generateToken(user.getUsername());
        } else {
            // Failed login attempt
            int attempts = user.getFailedAttempts() + 1;
            user.setFailedAttempts(attempts);
            
            if (attempts >= maxFailedAttempts) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(lockDurationMinutes));
                userRepository.save(user);
                auditService.logWithUser(user, "Account Locked", "User", user.getUserId(), "Account locked due to consecutive failed attempts");
                throw new RuntimeException("Account locked due to too many failed attempts. Try again in " + lockDurationMinutes + " minutes.");
            } else {
                userRepository.save(user);
                auditService.logWithUser(user, "Failed Login Attempt", "User", user.getUserId(), "Failed login attempt " + attempts);
                throw new RuntimeException("Invalid username or password. Remaining attempts: " + (maxFailedAttempts - attempts));
            }
        }
    }

    public void processForgotPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // Generate 15-minute reset token
        byte[] keyBytes = (jwtSecret.length() < 32) 
                ? (jwtSecret + "default-secret-padding-long-enough-for-security").getBytes(StandardCharsets.UTF_8)
                : jwtSecret.getBytes(StandardCharsets.UTF_8);
        
        String resetToken = Jwts.builder()
                .subject(user.getUsername())
                .claim("purpose", "password_reset")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000)) // 15 mins
                .signWith(Keys.hmacShaKeyFor(keyBytes))
                .compact();

        String resetLink = "http://localhost:" + serverPort + "/reset-password?token=" + resetToken;

        try {
            if (mailSender != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(user.getEmail());
                message.setSubject("MCET - Password Reset Request");
                message.setText("Click the following link to reset your password. The link is valid for 15 minutes:\n" + resetLink);
                mailSender.send(message);
            } else {
                throw new Exception("Mail sender not configured");
            }
            auditService.logWithUser(user, "Password Reset Requested", "User", user.getUserId(), "Reset link sent to " + email);
        } catch (Exception e) {
            // Log fallback reset link to console/audit logs for testing ease
            System.out.println("=================================================");
            System.out.println("SMTP Mail Fail: Fallback Password Reset Link:");
            System.out.println(resetLink);
            System.out.println("=================================================");
            auditService.logWithUser(user, "Password Reset Requested (Local Fallback)", "User", user.getUserId(), "Reset link printed to logs: " + resetLink);
        }
    }

    public void processResetPassword(String token, String newPassword) {
        byte[] keyBytes = (jwtSecret.length() < 32) 
                ? (jwtSecret + "default-secret-padding-long-enough-for-security").getBytes(StandardCharsets.UTF_8)
                : jwtSecret.getBytes(StandardCharsets.UTF_8);

        try {
            var claims = Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(keyBytes))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String purpose = claims.get("purpose", String.class);
            if (!"password_reset".equals(purpose)) {
                throw new RuntimeException("Invalid token purpose");
            }

            String username = claims.getSubject();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setPasswordHash(passwordEncoder.encode(newPassword));
            user.setFailedAttempts(0);
            user.setLockedUntil(null);
            userRepository.save(user);

            auditService.logWithUser(user, "Password Reset Complete", "User", user.getUserId(), "Password was successfully reset");
        } catch (Exception e) {
            throw new RuntimeException("Invalid or expired password reset token: " + e.getMessage());
        }
    }
}
