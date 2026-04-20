package org.example.web_test_openapi.service;

import lombok.RequiredArgsConstructor;
import org.example.web_test_openapi.config.AppProperties;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;

@Service
@RequiredArgsConstructor
public class UrlValidator {

    private final AppProperties appProperties;

    /**
     * Валидирует URL: только localhost, 127.0.0.1
     */
    public void validate(String url) {
        String host = getHostPart(url);
        if (host == null) {
            throw new IllegalArgumentException("Host is required");
        }

        boolean allowed = appProperties.getSecurity().getAllowedHosts().stream()
                .anyMatch(pattern -> matchesPattern(host, pattern));

        if (!allowed) {
            throw new IllegalArgumentException(
                    "Host '%s' not allowed. Permitted: %s"
                            .formatted(host, appProperties.getSecurity().getAllowedHosts()));
        }
    }

    /**
     *
     * @param url
     * @return часть после парсинга http(s):// {}
     */
    private static String getHostPart(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL cannot be empty");
        }

        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new IllegalArgumentException("Invalid URL syntax: " + url, e);
        }

        if (!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("Only http/https schemes allowed");
        }

        return uri.getHost();
    }

    private boolean matchesPattern(String host, String pattern) {
        if (pattern.equals(host)) return true;
        if (pattern.startsWith("*.")) {
            String suffix = pattern.substring(1); // .internal
            return host.endsWith(suffix);
        }
        return false;
    }
}
