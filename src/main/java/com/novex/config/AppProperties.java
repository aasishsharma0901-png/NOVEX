package com.novex.config;

import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Admin admin, Mail mail, Cors cors) {
    public record Jwt(String secret, Duration ttl) {}
    public record Admin(String email, String password) {}
    public record Mail(
    	    boolean enabled,
    	    String provider,
    	    String from,
    	    String to,
    	    String resendApiKey
    	) {}
    public record Cors(List<String> allowedOrigins) {}
}