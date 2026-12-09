package com.example.course_management_system.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.course_management_system.services.PasswordMigrationService;

/**
 * Runs the plain-text to BCrypt upgrade at startup only when explicitly enabled:
 *
 * <pre>app.security.migrate-legacy-passwords=true</pre>
 *
 * Back up the database first, run once, then switch the flag off again.
 */
@Configuration
public class PasswordMigrationRunner {

    private static final Logger log = LoggerFactory.getLogger(PasswordMigrationRunner.class);

    @Bean
    @ConditionalOnProperty(name = "app.security.migrate-legacy-passwords", havingValue = "true")
    CommandLineRunner migrateLegacyPasswords(PasswordMigrationService migrationService) {
        return args -> {
            int upgraded = migrationService.upgradeLegacyPasswords();
            log.info("Password migration finished: {} legacy password(s) re-hashed with BCrypt", upgraded);
        };
    }
}
