package com.novex.auth;

import com.novex.common.RateLimiter;
import com.novex.common.TooManyRequestsException;
import java.time.Duration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final int MAX_FAILURES = 10;
    private static final Duration LOCK_WINDOW = Duration.ofMinutes(15);

    private final AdminUserRepository repo;
    private final PasswordEncoder encoder;
    private final TokenService tokens;
    private final RateLimiter limiter;
    /** Compared against when the email is unknown, so response time does not reveal it. */
    private final String dummyHash;

    public AuthService(AdminUserRepository repo, PasswordEncoder encoder,
                       TokenService tokens, RateLimiter limiter) {
        this.repo = repo;
        this.encoder = encoder;
        this.tokens = tokens;
        this.limiter = limiter;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    public LoginResponse login(LoginRequest request, String clientIp) {
        String key = "login:" + clientIp;
        if (limiter.isBlocked(key, MAX_FAILURES)) {
            throw new TooManyRequestsException("Too many failed attempts. Try again in a few minutes.");
        }

        AdminUser admin = repo.findByEmailIgnoreCase(request.email()).orElse(null);
        boolean matches = encoder.matches(
            request.password(), admin != null ? admin.getPasswordHash() : dummyHash);

        if (admin == null || !matches) {
            limiter.hit(key, LOCK_WINDOW);
            throw new InvalidCredentialsException();
        }
        limiter.clear(key);
        return tokens.issue(admin);
    }
}