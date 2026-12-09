package com.example.course_management_system.services;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.course_management_system.models.Users;
import com.example.course_management_system.repositories.UsersRepository;

/**
 * One-off upgrade of legacy plain-text passwords to BCrypt.
 *
 * The original version of this project used NoOpPasswordEncoder, so existing
 * rows in the Users table may still hold plain-text passwords. After switching
 * to BCryptPasswordEncoder those users could no longer log in. This service
 * re-hashes every password that is not already a BCrypt hash. It is idempotent:
 * running it again leaves already-hashed rows untouched.
 */
@Service
public class PasswordMigrationService {

    private static final Pattern BCRYPT_HASH =
            Pattern.compile("^\\$2[aby]?\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationService(UsersRepository usersRepository, PasswordEncoder passwordEncoder) {
        this.usersRepository = usersRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public static boolean isBcryptHash(String value) {
        return value != null && BCRYPT_HASH.matcher(value).matches();
    }

    /** @return number of users whose password was re-hashed */
    @Transactional
    public int upgradeLegacyPasswords() {
        List<Users> changed = new ArrayList<>();
        for (Users user : usersRepository.findAll()) {
            String stored = user.getPassword();
            if (stored == null || stored.isEmpty() || isBcryptHash(stored)) {
                continue;
            }
            user.setPassword(passwordEncoder.encode(stored));
            changed.add(user);
        }
        if (!changed.isEmpty()) {
            usersRepository.saveAll(changed);
        }
        return changed.size();
    }
}
