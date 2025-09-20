package com.university.exams.service;

import com.university.exams.domain.Course;
import com.university.exams.repository.CourseRepository;
import com.university.exams.repository.ExamRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CourseService {
    private final CourseRepository repo;
    private final ExamRepository exams;

    public CourseService(CourseRepository repo, ExamRepository exams) {
        this.repo = repo; this.exams = exams;
    }

    @Transactional
    public Long create(String code, String name) {
        if (repo.existsByCode(code)) throw new ResponseStatusException(HttpStatus.CONFLICT, "CODE_IN_USE");
        return repo.save(new Course(code, name)).getId();
    }

    @Transactional(readOnly = true)
    public List<Course> list() { return repo.findAll(); }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND");
        if (exams.existsByCourse_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "COURSE_IN_USE");
        repo.deleteById(id);
    }
}
