package com.novex.auth;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.novex.config.AppProperties;
import com.novex.config.JwtConfig;
import java.time.Duration;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

class TokenServiceTest {

    private static final Duration TTL = Duration.ofHours(2);

    private static SecretKey key(String secret) {
        return new SecretKeySpec(secret.getBytes(UTF_8), "HmacSHA256");
    }

    private final JwtConfig config = new JwtConfig();
    private final SecretKey key = key("test-secret-key-with-at-least-32-chars!!");

    private LoginResponse issueToken() {
        AppProperties props = new AppProperties(new AppProperties.Jwt("unused", TTL), null, null, null);
        TokenService service = new TokenService(config.jwtEncoder(key), props);
        return service.issue(new AdminUser("admin@example.com", "hash"));
    }

    @Test
    void anIssuedTokenCanBeDecodedAndCarriesTheAdminIdentity() {
        LoginResponse response = issueToken();

        Jwt jwt = config.jwtDecoder(key).decode(response.token());

        assertThat(jwt.getSubject()).isEqualTo("admin@example.com");
        assertThat(jwt.getClaimAsString("iss")).isEqualTo(JwtConfig.ISSUER);
    }

    @Test
    void theTokenExpiresAfterTheConfiguredTime() {
        Jwt jwt = config.jwtDecoder(key).decode(issueToken().token());

        assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(TTL);
    }

    @Test
    void aTokenSignedWithAnotherKeyIsRejected() {
        String token = issueToken().token();
        JwtDecoder otherDecoder = config.jwtDecoder(key("a-completely-different-secret-key-123456"));

        assertThatThrownBy(() -> otherDecoder.decode(token)).isInstanceOf(JwtException.class);
    }
}