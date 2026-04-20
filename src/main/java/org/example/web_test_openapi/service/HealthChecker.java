package org.example.web_test_openapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.web_test_openapi.model.entity.TestResult;
import org.example.web_test_openapi.model.enums.TestType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Duration;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class HealthChecker {

    private final WebClient webClient;
    private final Duration timeout;

    /**
     * Проверяет, что приложение работает и отвечает, подразумевается,
     * что контроллер входного приложения принимает запросы на эндпоинте
     * http://localhost:8080/actuator/health или http://127.0.0.1:8080/actuator/health
     * если всё ок, возвращается 200 статус или 503 (сервер просто перегружен)
     * иначе просто статус полученной ошибки в виде true|false диапазона от 200 до 300
     *
     * @param baseUrl
     * @param endpointPath
     * @return
     */
    public TestResult checkHealth(String baseUrl, String endpointPath) {
        String url = baseUrl + (endpointPath.startsWith("/") ? endpointPath : "/" + endpointPath);

        try {
            var response = webClient.get()
                    .uri(url)
                    .header("Accept", "application/json")
                    .retrieve()
                    .toEntity(String.class)
                    .timeout(timeout)
                    .block();


            // обработка на null добавлена
            int status = Objects.requireNonNull(response)
                    .getStatusCode().value();

            // преобразование в строку
            String body = response.getBody();

            boolean isHealthy = isHealthResponseOk(status, body);

            return TestResult.builder()
                    .testType(TestType.HEALTH)
                    .passed(isHealthy)
                    .httpStatus(status)
                    .rawResponse(truncateForLog(body))
                    .errorMessage(isHealthy ? null : buildHealthErrorMessage(status, body))
                    .build();

        } catch (WebClientResponseException e) {
            return failedResult("HTTP %d: %s".formatted(e.getStatusCode().value(), e.getMessage()));
        } catch (Exception e) {
            log.error("Health check failed for {}", url, e);
            return failedResult("Unexpected error: " + e.getMessage());
        }
    }

    private boolean isHealthResponseOk(int status, String body) {
        if (body != null && !body.isBlank() && body.contains("\"status\"")) {
            return body.contains("\"status\":\"UP\"") ||
                    body.contains("\"status\":\"up\"");
        }
        if (body != null && !body.isBlank()) {
            return status == 200 || status == 503;
        }
        return status >= 200 && status < 300;
    }

    // отвечает за обработку статусных ошибок
    private String buildHealthErrorMessage(int status, String body) {
        if (body == null || body.isBlank()) {
            return "Empty response with status " + status;
        }
        if (!body.contains("\"status\"")) {
            return "Response missing 'status' field (got: " + truncateForLog(body) + ")";
        }
        return "Status field indicates DOWN or unknown value";
    }

    // за возврат прочих ошибок
    private TestResult failedResult(String error) {
        return TestResult.builder()
                .testType(TestType.HEALTH)
                .passed(false)
                .errorMessage(error)
                .build();
    }

    // Обрезка, если длина логов больше 500
    private String truncateForLog(String body) {
        if (body == null) return null;
        return body.length() > 500 ? body.substring(0, 500) + "..." : body;
    }
}