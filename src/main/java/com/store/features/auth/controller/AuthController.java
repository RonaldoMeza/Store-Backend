package com.store.features.auth.controller;

import com.google.firebase.auth.FirebaseAuthException;
import com.store.features.auth.dto.LoginResponse;
import com.store.features.auth.service.AuthService;
import com.store.features.users.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://127.0.0.1:3000"}, allowCredentials = "true")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestHeader("Authorization") String authHeader) {
        // Validación básica del header Authorization (Bearer <token>)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing Bearer Token");
        }

        String token = authHeader.substring(7);

        try {
            // Verifica el token con Firebase y registra/provisiona al usuario si es necesario
            User user = authService.login(token);
            return ResponseEntity.ok(LoginResponse.from(user));
        } catch (FirebaseAuthException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Token: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Login failed: " + e.getMessage());
        }
    }
}
