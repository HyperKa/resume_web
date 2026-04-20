package org.example.web_test_openapi.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class WebClientConfig {

    private final AppProperties appProperties;

    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
                .clone()
                .filter(logRequest())
                .filter(filterSensitiveHeaders())
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(2 * 1024 * 1024)) // 2MB limit
                .build();
    }

    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            log.debug("→ {} {}", request.method(), request.url());
            return Mono.just(request);
        });
    }

    private ExchangeFilterFunction filterSensitiveHeaders() {
        return ExchangeFilterFunction.ofRequestProcessor(request -> {
            var filtered = request.mutate()
                    .headers(headers -> {
                        if (headers.containsKey("Authorization")) headers.remove("Authorization");
                        if (headers.containsKey("Cookie")) headers.remove("Cookie");
                    })
                    .build();
            return Mono.just(filtered);
        });
    }

    @Bean
    public Duration timeout() {
        return Duration.ofSeconds(appProperties.getTest().getTimeoutSeconds());
    }
}
