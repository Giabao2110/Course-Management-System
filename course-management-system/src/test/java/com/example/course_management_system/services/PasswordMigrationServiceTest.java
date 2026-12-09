package com.example.course_management_system.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.course_management_system.models.Users;
import com.example.course_management_system.repositories.UsersRepository;

@ExtendWith(MockitoExtension.class)
class PasswordMigrationServiceTest {

    @Mock
    private UsersRepository usersRepository;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();
    private PasswordMigrationService service;

    @BeforeEach
    void setUp() {
        service = new PasswordMigrationService(usersRepository, encoder);
    }

    private static Users user(String username, String password) {
        return new Users(username, password, "First", "Last", "", username + "@example.invalid", "", "student");
    }

    @Test
    @DisplayName("Plain-text passwords are re-hashed and still verify against the original value")
    void plainTextPasswordsAreUpgraded() {
        Users legacy = user("legacy", "secret123");
        when(usersRepository.findAll()).thenReturn(List.of(legacy));

        int upgraded = service.upgradeLegacyPasswords();

        assertEquals(1, upgraded);
        assertTrue(PasswordMigrationService.isBcryptHash(legacy.getPassword()));
        assertTrue(encoder.matches("secret123", legacy.getPassword()));
        verify(usersRepository).saveAll(List.of(legacy));
    }

    @Test
    @DisplayName("Running the migration twice does not double-hash existing BCrypt values")
    void migrationIsIdempotent() {
        String hash = encoder.encode("already-hashed");
        Users modern = user("modern", hash);
        when(usersRepository.findAll()).thenReturn(List.of(modern));

        int upgraded = service.upgradeLegacyPasswords();

        assertEquals(0, upgraded);
        assertEquals(hash, modern.getPassword());
        verify(usersRepository, never()).saveAll(anyList());
    }

    @Test
    @DisplayName("BCrypt detector accepts real hashes and rejects plain text")
    void detectsBcryptHashes() {
        assertTrue(PasswordMigrationService.isBcryptHash(encoder.encode("x")));
        assertFalse(PasswordMigrationService.isBcryptHash("password"));
        assertFalse(PasswordMigrationService.isBcryptHash("$2a$10$tooShort"));
        assertFalse(PasswordMigrationService.isBcryptHash(null));
    }
}
