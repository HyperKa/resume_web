package org.example.web_test_openapi.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.web_test_openapi.model.enums.TestType;

@Entity
@Table(name = "test_results")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "test_run_id", nullable = false)
    private TestRun testRun;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestType testType;  // HEALTH, CONTRACT

    @Column(nullable = false)
    private Boolean passed;

    private String errorMessage;  // null если passed=true

    @Column(columnDefinition = "TEXT")
    private String rawResponse;   // сырой ответ для дебага

    private Integer httpStatus;   // код ответа, если был HTTP-запрос
}
