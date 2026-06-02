package com.cseams.controller;

import com.cseams.dto.LoginRequest;
import com.cseams.dto.LoginResponse;
import com.cseams.model.User;
import com.cseams.repository.UserRepository;
import com.cseams.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    // --- Page Routes ---
    @GetMapping("/login")
    public String loginPage(HttpServletRequest request) {
        // If already authenticated (via cookie/JWT), redirect to appropriate dashboard
        return "auth/login";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam("token") String token, Model model) {
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        // Clear JWT cookie
        Cookie cookie = new Cookie("jwt", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
        return "redirect:/login?logout";
    }

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    // --- REST APIs ---
    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        try {
            String token = authService.authenticateUser(loginRequest.getUsernameOrEmail(), loginRequest.getPassword());
            
            // Get user info
            Optional<User> userOpt = loginRequest.getUsernameOrEmail().contains("@")
                    ? userRepository.findByEmail(loginRequest.getUsernameOrEmail())
                    : userRepository.findByUsername(loginRequest.getUsernameOrEmail());
            
            User user = userOpt.get();

            // Set cookie for browser sessions
            Cookie cookie = new Cookie("jwt", token);
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(8 * 60 * 60); // 8 hours
            response.addCookie(cookie);

            LoginResponse loginResponse = LoginResponse.builder()
                    .token(token)
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .id(user.getUserId())
                    .build();

            return ResponseEntity.ok(loginResponse);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/api/auth/forgot-password")
    @ResponseBody
    public ResponseEntity<?> forgotPassword(@RequestParam("email") String email) {
        try {
            authService.processForgotPassword(email);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Password reset instructions have been sent to your email.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/api/auth/reset-password")
    @ResponseBody
    public ResponseEntity<?> resetPassword(@RequestParam("token") String token, @RequestParam("password") String password) {
        try {
            authService.processResetPassword(token, password);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Your password has been reset successfully.");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
