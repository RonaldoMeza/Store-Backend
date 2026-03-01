package com.store.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class FirebaseConfig {

    @Value("${FIREBASE_SERVICE_ACCOUNT_KEY:}")
    private String firebaseServiceAccountKey;

    @Bean
    public FirebaseApp firebaseApp() throws IOException {
        try {
            if (!StringUtils.hasText(firebaseServiceAccountKey)) {
                // Fallback cuando no existe la variable de entorno (CI/CD o local sin credenciales)
                // Se registra una advertencia y se intenta usar credenciales por defecto si existen
                System.out.println("ADVERTENCIA: FIREBASE_SERVICE_ACCOUNT_KEY está vacío.");
                if (FirebaseApp.getApps().isEmpty()) {
                     return FirebaseApp.initializeApp(); // Puede funcionar con credenciales por defecto
                }
                return FirebaseApp.getInstance();
            }

            String normalized = firebaseServiceAccountKey.trim();
            if ((normalized.startsWith("'") && normalized.endsWith("'")) ||
                (normalized.startsWith("\"") && normalized.endsWith("\""))) {
                normalized = normalized.substring(1, normalized.length() - 1).trim();
            }

            ByteArrayInputStream serviceAccountStream = new ByteArrayInputStream(
                    normalized.getBytes(StandardCharsets.UTF_8));

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccountStream))
                    .build();
            
            if (FirebaseApp.getApps().isEmpty()) {
                return FirebaseApp.initializeApp(options);
            }
            return FirebaseApp.getInstance();
        } catch (Exception e) {
            System.out.println("Error de configuración de Firebase: " + e.getMessage());
            throw e;
        }
    }
}
