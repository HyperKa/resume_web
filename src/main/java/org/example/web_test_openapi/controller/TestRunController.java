package org.example.web_test_openapi.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.web_test_openapi.dto.request.StartTestRequest;
import org.example.web_test_openapi.dto.response.TestRunDetails;
import org.example.web_test_openapi.dto.response.TestRunSummary;
import org.example.web_test_openapi.service.TestOrchestrator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/api/runs")
@RequiredArgsConstructor
public class TestRunController {

    private final TestOrchestrator orchestrator;

    // HTMX: форма → запуск теста → возврат фрагмента таблицы
    @PostMapping
    public String startTest(@Valid @ModelAttribute StartTestRequest request,
                            Model model) {
        Long runId = orchestrator.startTestRun(request);
        model.addAttribute("runId", runId);
        return "fragments/run-status :: status[runId=${runId}]"; // HTMX swap
    }

    // REST: получение истории (для AJAX/HTMX)
    @GetMapping
    @ResponseBody
    public List<TestRunSummary> getRecentRuns(@RequestParam(defaultValue = "10") int limit) {
        return orchestrator.getRecentRuns(limit);
    }

    // REST: детали запуска (для модального окна "show details")
    @GetMapping("/{id}")
    @ResponseBody
    public TestRunDetails getDetails(@PathVariable Long id) {
        return orchestrator.getRunDetails(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
