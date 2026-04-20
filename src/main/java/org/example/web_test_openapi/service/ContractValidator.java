package org.example.web_test_openapi.service;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Paths;
import io.swagger.parser.OpenAPIParser;
import io.swagger.v3.parser.core.models.ParseOptions;
import io.swagger.v3.parser.core.models.SwaggerParseResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.web_test_openapi.model.entity.TestResult;
import org.example.web_test_openapi.model.enums.TestType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContractValidator {

    private final WebClient webClient;
    private final Duration timeout;

    /**
     * Парсит OpenAPI документацию
     *
     * @param baseUrl
     * @param endpointPath
     * @return TestResult (для подробного просмотра логов)
     */
    public TestResult validateContract(String baseUrl, String endpointPath) {
        String url = baseUrl + (endpointPath.startsWith("/") ? endpointPath : "/" + endpointPath);

        try {
            String specJson = webClient.get()
                    .uri(url)
                    .header("Accept", "application/json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(timeout);

            if (specJson == null || specJson.isBlank()) {
                return failedResult("OpenAPI spec is empty");
            }

            // Парсинг через swagger-parser
            ParseOptions options = new ParseOptions();
            options.setResolve(true);

            SwaggerParseResult result = new OpenAPIParser().readContents(specJson, null, options);

            if (result.getMessages() != null && !result.getMessages().isEmpty()) {
                String errors = result.getMessages().stream()
                        .collect(Collectors.joining("; "));
                return failedResult("Spec invalid: " + errors);
            }

            OpenAPI openApi = result.getOpenAPI();
            if (openApi == null) {
                return failedResult("Failed to parse OpenAPI spec");
            }

            Paths paths = openApi.getPaths();
            if (paths == null || paths.isEmpty()) {
                return failedResult("OpenAPI spec has no paths defined");
            }

            return TestResult.builder()
                    .testType(TestType.CONTRACT)
                    .passed(true)
                    .httpStatus(200)
                    .rawResponse(truncateForLog(specJson))
                    .build();

        } catch (WebClientResponseException e) {
            return failedResult("HTTP " + e.getStatusCode().value() + ": " + e.getMessage());
        } catch (Exception e) {
            log.error("Contract validation failed for {}", url, e);
            return failedResult("Parse error: " + e.getMessage());
        }
    }

    private TestResult failedResult(String error) {
        return TestResult.builder()
                .testType(TestType.CONTRACT)
                .passed(false)
                .errorMessage(error)
                .build();
    }

    private String truncateForLog(String body) {
        if (body == null) return null;
        return body.length() > 5000 ? body.substring(0, 5000) + "..." : body;
    }
}