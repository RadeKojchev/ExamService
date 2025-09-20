package com.university.exams.rest;

import com.university.exams.domain.ExamSession;
import com.university.exams.dto.session.CreateSessionRequest;
import com.university.exams.service.SessionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class SessionQueryController {

    private final SessionService service;

    public SessionQueryController(SessionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateSessionRequest req) {
        ExamSession s = new ExamSession(req.name, req.startDate, req.endDate, req.current);
        Long id = service.create(s);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @GetMapping("/current")
    public ResponseEntity<?> current() {
        return service.getCurrent()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);    // <-- use the injected 'service' field
        return ResponseEntity.noContent().build();
    }
}
