package org.example.web_test_openapi.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.web_test_openapi.dto.request.StartTestRequest;
import org.example.web_test_openapi.dto.response.TestRunDetails;
import org.example.web_test_openapi.dto.response.TestRunSummary;
import org.example.web_test_openapi.model.entity.TestResult;
import org.example.web_test_openapi.model.entity.TestRun;
import org.example.web_test_openapi.model.enums.TestStatus;
import org.example.web_test_openapi.repository.TestRunRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Semaphore;

@Service
@RequiredArgsConstructor
@Slf4j
/*
    Главный сервис, отвечающий за проверку документации OpenAPI
    Сначала происходит проверка в UrlValidator на localhost|http|https (1)
    Происходит создание асинхронного объекта (2) и запуск (3).
    Возвращается первый сохраненный в бд объект
 */
public class TestOrchestrator { // Без implements

    private final UrlValidator urlValidator;
    private final HealthChecker healthChecker;
    private final ContractValidator contractValidator;
    private final TestRunRepository repository;
    @Qualifier("applicationTaskExecutor")
    private final TaskExecutor taskExecutor;
    private final Semaphore concurrentRuns;

    @Transactional
    public Long startTestRun(StartTestRequest request) {
        // (1)
        urlValidator.validate(request.getTargetUrl());

        // (2)
        TestRun run = TestRun.builder()
                .targetUrl(request.getTargetUrl())
                .healthEndpointUsed(request.getHealthEndpoint())
                .openApiEndpointUsed(request.getOpenApiEndpoint())
                .startTime(Instant.now())
                .status(TestStatus.RUNNING)
                .build();
        repository.save(run);

        // (3)
        taskExecutor.execute(() -> executeTests(run.getId(), request));
        return run.getId();
    }

    private void executeTests(Long runId, StartTestRequest request) {
        TestRun run = repository.findById(runId)
                .orElseThrow(() -> new IllegalStateException("Run not found: " + runId));

        try {
            concurrentRuns.acquire();

            // проверка работоспособности сервера
            TestResult health = healthChecker.checkHealth(
                    request.getTargetUrl(), request.getHealthEndpoint());
            run.addResult(health);

            // сохранение результата проверки приожения в бд
            repository.save(run);

            // валидация контракта из OpenAPI входного приложения
            if (Boolean.TRUE.equals(health.getPassed())) {
                TestResult contract = contractValidator.validateContract(
                        request.getTargetUrl(), request.getOpenApiEndpoint());
                run.addResult(contract);
            }

            boolean allPassed = run.getResults().stream()
                    .allMatch(r -> Boolean.TRUE.equals(r.getPassed()));

            // завершение обработки - установка статуса (PASSED, FAILED) и финального времени
            run.complete(allPassed ? TestStatus.PASSED : TestStatus.FAILED);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            run.complete(TestStatus.FAILED);
        } catch (Exception e) {
            log.error("Test execution failed for run {}", runId, e);
            run.complete(TestStatus.FAILED);
        } finally {
            concurrentRuns.release();
            repository.save(run);
        }
    }

    @Transactional(readOnly = true)
    public Optional<TestRunSummary> getRunSummary(Long runId) {
        return repository.findById(runId).map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public Optional<TestRunDetails> getRunDetails(Long runId) {
        return repository.findById(runId).map(this::toDetails);
    }

    @Transactional(readOnly = true)
    public List<TestRunSummary> getRecentRuns(int limit) {
        return repository.findTop10ByOrderByStartTimeDesc()
                .stream()
                .map(this::toSummary)
                .toList();
    }

    private TestRunSummary toSummary(TestRun run) {
        long duration = run.getEndTime() != null
                ? Duration.between(run.getStartTime(), run.getEndTime()).toMillis()
                : 0;
        return TestRunSummary.builder()
                .id(run.getId())
                .targetUrl(run.getTargetUrl())
                .startTime(run.getStartTime())
                .status(run.getStatus())
                .durationMs(duration)
                .build();
    }

    private TestRunDetails toDetails(TestRun run) {
        return TestRunDetails.builder()
                .id(run.getId())
                .targetUrl(run.getTargetUrl())
                .status(run.getStatus())
                .startTime(run.getStartTime())
                .endTime(run.getEndTime())
                .results(run.getResults().stream()
                        .map(r -> TestRunDetails.ResultItem.builder()
                                .testType(r.getTestType())
                                .passed(r.getPassed())
                                .errorMessage(r.getErrorMessage())
                                .httpStatus(r.getHttpStatus())
                                .rawResponse(r.getRawResponse())
                                .build())
                        .toList())
                .build();
    }
}