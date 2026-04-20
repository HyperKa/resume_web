package org.example.web_test_openapi.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.web_test_openapi.model.enums.TestStatus;
import org.example.web_test_openapi.model.enums.TestType;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestRunDetails {
    private Long id;
    private String targetUrl;
    private TestStatus status;
    private Instant startTime;
    private Instant endTime;
    private List<ResultItem> results;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ResultItem {
        private TestType testType;
        private Boolean passed;
        private String errorMessage;
        private Integer httpStatus;
        private String rawResponse;  // только для отладки, не логировать секреты!
    }
}
