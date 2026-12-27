package com.novex.mail;

import com.novex.config.AppProperties;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Sends email through Resend's HTTPS API, for hosts that block SMTP. */
@Component
public class ResendClient {

    private static final URI ENDPOINT = URI.create("https://api.resend.com/emails");

    private final HttpClient http = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5))
        .build();
    private final AppProperties props;

    public ResendClient(AppProperties props) {
        this.props = props;
    }

    public void send(String from, List<String> to, String replyTo, String subject, String text)
            throws IOException, InterruptedException {
        String key = props.mail().resendApiKey();
        if (key == null || key.isBlank()) {
            throw new IllegalStateException("RESEND_API_KEY is not set");
        }
        if (from == null || from.isBlank()) {
            throw new IllegalStateException("MAIL_FROM is not set");
        }

        String json = "{\"from\":" + quote(from)
            + ",\"to\":[" + to.stream().map(ResendClient::quote).collect(Collectors.joining(",")) + "]"
            + ",\"reply_to\":" + quote(replyTo)
            + ",\"subject\":" + quote(subject)
            + ",\"text\":" + quote(text) + "}";

        HttpRequest request = HttpRequest.newBuilder(ENDPOINT)
            .timeout(Duration.ofSeconds(10))
            .header("Authorization", "Bearer " + key.strip())
            .header("Content-Type", "application/json")
            .header("User-Agent", "novex-backend")
            .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
            .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IllegalStateException(
                "Resend returned HTTP " + response.statusCode() + ": " + response.body());
        }
    }

    /** Minimal JSON string escaping, so no extra library is needed. */
    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        return sb.append('"').toString();
    }
}