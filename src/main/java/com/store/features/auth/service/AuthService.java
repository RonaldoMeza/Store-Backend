package com.store.features.auth.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.store.features.users.entity.User;
import com.store.features.users.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;

    @Value("${bootstrap.admin.email:admin@dnk.store}")
    private String bootstrapAdminEmail;

    /**
     * Verifica el token de Firebase y asegura que el usuario exista en la BD.
     * Si no existe, lo crea.
     */
    @Transactional
    public User login(String token) throws FirebaseAuthException {
        FirebaseToken decodedToken = FirebaseAuth.getInstance().verifyIdToken(token);
        String uid = decodedToken.getUid();
        String email = decodedToken.getEmail();
        String name = decodedToken.getName();
        String picture = decodedToken.getPicture();

        Optional<User> existingUser = userRepository.findByFirebaseUid(uid);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            // Actualizar nombre y foto solo si están vacíos en BD
            boolean updated = false;
            if (name != null && !name.isBlank() && (user.getName() == null || user.getName().isBlank())) {
                user.setName(name);
                updated = true;
            }
            if (picture != null && !picture.isBlank() && (user.getPhotoUrl() == null || user.getPhotoUrl().isBlank())) {
                user.setPhotoUrl(picture);
                updated = true;
            }
            
            if (updated) {
                return userRepository.save(user);
            }
            return user;
        } else {
            // Verifica si existe por email para evitar duplicados en migraciones
            Optional<User> byEmail = userRepository.findByEmail(email);
            if (byEmail.isPresent()) {
                User user = byEmail.get();
                user.setFirebaseUid(uid); // Vincula el nuevo UID
                return userRepository.save(user);
            }
            
            // Nuevo usuario
            User.UserRole role = User.UserRole.GENERAL;
            if (email != null && email.equalsIgnoreCase(bootstrapAdminEmail)) {
                role = User.UserRole.ADMIN;
                log.info("Bootstrapping ADMIN user: {}", email);
            }

            User newUser = User.builder()
                    .firebaseUid(uid)
                    .email(email)
                    .name(name)
                    .photoUrl(picture)
                    .role(role)
                    .status(User.UserStatus.ACTIVE)
                    .build();

            return userRepository.save(newUser);
        }
    }
}
