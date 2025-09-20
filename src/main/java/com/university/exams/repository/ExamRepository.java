package com.university.exams.repository;

import com.university.exams.domain.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findBySessionId(Long sessionId);

    // For conflicts
    List<Exam> findByRoom_IdAndDate(Long roomId, LocalDate date);
    List<Exam> findByTeacher_IdAndDate(Long teacherId, LocalDate date);

    // For “in-use” delete checks
    boolean existsByCourse_Id(Long courseId);
    boolean existsByTeacher_Id(Long teacherId);
    boolean existsByRoom_Id(Long roomId);
    boolean existsBySession_Id(Long sessionId);

    List<com.university.exams.domain.Exam> findByTeacherIdAndDateBetween(Long teacherId, LocalDate from, LocalDate to);

}
