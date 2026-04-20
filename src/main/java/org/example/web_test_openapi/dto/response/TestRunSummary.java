package org.example.web_test_openapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.web_test_openapi.model.enums.TestStatus;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRunSummary {
    private Long id;
    private String targetUrl;
    private Instant startTime;
    private TestStatus status;
    private long durationMs;  // вычисляется на фронтенде или в сервисе
}
