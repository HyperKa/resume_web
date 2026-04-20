package org.example.web_test_openapi.repository;

import org.example.web_test_openapi.model.entity.TestRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestRunRepository extends JpaRepository<TestRun, Long> {
    List<TestRun> findTop10ByOrderByStartTimeDesc();
}
