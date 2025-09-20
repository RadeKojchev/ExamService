package com.university.exams.service;

import com.university.exams.domain.Teacher;
import com.university.exams.repository.ExamRepository;
import com.university.exams.repository.TeacherRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TeacherService {
    private final TeacherRepository repo;
    private final ExamRepository exams;

    public TeacherService(TeacherRepository repo, ExamRepository exams) {
        this.repo = repo; this.exams = exams;
    }

    @Transactional
    public Long create(String fullName) { return repo.save(new Teacher(fullName)).getId(); }

    @Transactional(readOnly = true)
    public List<Teacher> list() { return repo.findAll(); }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "TEACHER_NOT_FOUND");
        if (exams.existsByTeacher_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "TEACHER_IN_USE");
        repo.deleteById(id);
    }
}
