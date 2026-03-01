package com.store.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StartupLogger {

    private static final Logger log = LoggerFactory.getLogger(StartupLogger.class);

    @Value("${server.port}")
    private String serverPort;

    @Value("${spring.application.name:backend}")
    private String applicationName;

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        log.info("{} listo en http://localhost:{}", applicationName, serverPort);
        log.info("Health disponible en http://localhost:{}/api/health", serverPort);
    }
}
