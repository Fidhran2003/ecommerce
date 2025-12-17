package com.fidhran.ecommerce.controller;

import com.fidhran.ecommerce.dto.UserLoginDTO;
import com.fidhran.ecommerce.dto.UserRegisterDTO;
import com.fidhran.ecommerce.entity.User;
import com.fidhran.ecommerce.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    // ✅ Constructor-based injection (no AuthenticationManager, no JwtUtil)
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ✅ REGISTER USER
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegisterDTO dto) {
        try {
            User created = userService.register(dto);
            // password already encoded in service; do NOT expose it
            created.setPassword(null);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException ex) {
            // e.g. email already used, role not found
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed", "details", ex.getMessage()));
        }
    }

    // ✅ SIMPLE LOGIN (NO JWT) – just verify email/password and return user info
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginDTO dto) {
        try {
            // userService.authenticate validates password and returns safe copy
            User user = userService.authenticate(dto);
            // ensure password not sent back
            user.setPassword(null);

            return ResponseEntity.ok(user);
        } catch (IllegalArgumentException ex) {
            // invalid credentials
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid email or password"));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Login failed", "details", ex.getMessage()));
        }
    }
}
