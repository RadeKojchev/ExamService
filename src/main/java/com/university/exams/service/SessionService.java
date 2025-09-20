package com.university.exams.service;

import com.university.exams.domain.ExamSession;
import com.university.exams.repository.ExamRepository;
import com.university.exams.repository.ExamSessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class SessionService {
    private final ExamSessionRepository repo;
    private final ExamRepository exams;

    public SessionService(ExamSessionRepository repo, ExamRepository exams) {
        this.repo = repo; this.exams = exams;
    }

    @Transactional
    public Long create(ExamSession s) {
        if (s.isCurrent()) repo.clearCurrent();
        return repo.save(s).getId();
    }

    @Transactional(readOnly = true)
    public Optional<ExamSession> getCurrent() {
        return repo.findByIsCurrentTrue();
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND");
        }
        if (exams.existsBySession_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SESSION_IN_USE");
        }
        repo.deleteById(id);
    }
}
