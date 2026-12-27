package com.novex.auth;

import com.novex.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first admin from ADMIN_EMAIL / ADMIN_PASSWORD if it does not exist yet. */
@Component
public class AdminSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final AdminUserRepository repo;
    private final PasswordEncoder encoder;
    private final AppProperties props;

    public AdminSeeder(AdminUserRepository repo, PasswordEncoder encoder, AppProperties props) {
        this.repo = repo;
        this.encoder = encoder;
        this.props = props;
    }

    @Override
    public void run(ApplicationArguments args) {
        String email = props.admin().email();
        String password = props.admin().password();

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            if (repo.count() == 0) {
                log.warn("No admin account exists. Set ADMIN_EMAIL and ADMIN_PASSWORD and restart.");
            }
            return;
        }
        if (password.length() < 12) {
            throw new IllegalStateException("ADMIN_PASSWORD must be at least 12 characters long");
        }
        String normalised = email.strip().toLowerCase();
        if (repo.existsByEmailIgnoreCase(normalised)) {
            return;
        }
        repo.save(new AdminUser(normalised, encoder.encode(password)));
        log.info("Created the initial admin account");
    }
}