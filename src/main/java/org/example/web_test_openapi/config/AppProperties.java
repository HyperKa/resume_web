package org.example.web_test_openapi.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "app")
@Data
public class AppProperties {
    private final Security security = new Security();
    private final Test test = new Test();

    @Data
    public static class Security {
        private List<String> allowedHosts = List.of("localhost", "127.0.0.1");
    }

    @Data
    public static class Test {
        private int maxConcurrentRuns = 3;
        private int timeoutSeconds = 5;
    }
}
