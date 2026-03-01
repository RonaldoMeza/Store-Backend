package com.store.features.users.controller;

import com.store.features.auth.dto.LoginResponse;
import com.store.features.users.dto.UpdateUserRequest;
import com.store.features.users.entity.User;
import com.store.features.users.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public LoginResponse me(Authentication authentication) {
        User user = getUser(authentication);
        return LoginResponse.from(user);
    }

    @PutMapping("/me")
    public LoginResponse update(Authentication authentication, @RequestBody UpdateUserRequest request) {
        User user = getUser(authentication);
        User updated = userService.update(user, request);
        return LoginResponse.from(updated);
    }

    private User getUser(Authentication authentication) {
        Object principal = authentication == null ? null : authentication.getPrincipal();
        if (!(principal instanceof User user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unauthorized");
        }
        return user;
    }
}
