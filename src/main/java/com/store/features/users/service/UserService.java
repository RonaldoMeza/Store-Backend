package com.store.features.users.service;

import com.store.features.users.dto.UpdateUserRequest;
import com.store.features.users.entity.User;
import com.store.features.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User update(User user, UpdateUserRequest request) {
        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name());
        }
        if (request.photoUrl() != null && !request.photoUrl().isBlank()) {
            user.setPhotoUrl(request.photoUrl());
        }
        return userRepository.save(user);
    }
}
