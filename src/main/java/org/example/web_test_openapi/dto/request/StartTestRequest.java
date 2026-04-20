package org.example.web_test_openapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StartTestRequest {

    @NotBlank(message = "URL обязателен")
    @Pattern(regexp = "^https?://(localhost|127\\.0\\.0\\.1|.*\\.internal)(:\\d+)?(/.*)?$",
            message = "Разрешены только localhost, 127.0.0.1 или *.internal")
    private String targetUrl;

    private String healthEndpoint = "/actuator/health";  // по умолчанию
    private String openApiEndpoint = "/v3/api-docs";     // по умолчанию
}
