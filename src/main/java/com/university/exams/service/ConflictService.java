package com.university.exams.service;

import com.university.exams.domain.Exam;
import com.university.exams.repository.ExamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ConflictService {

    private final ExamRepository exams;

    public ConflictService(ExamRepository exams) {
        this.exams = exams;
    }

    @Transactional(readOnly = true)
    public boolean hasRoomConflict(Long roomId, LocalDate date,
                                   LocalTime start, LocalTime end, Long ignoreExamId) {
        List<Exam> sameDay = exams.findByRoom_IdAndDate(roomId, date);
        return overlaps(sameDay, start, end, ignoreExamId);
    }

    @Transactional(readOnly = true)
    public boolean hasTeacherConflict(Long teacherId, LocalDate date,
                                      LocalTime start, LocalTime end, Long ignoreExamId) {
        List<Exam> sameDay = exams.findByTeacher_IdAndDate(teacherId, date);
        return overlaps(sameDay, start, end, ignoreExamId);
    }

    private boolean overlaps(List<Exam> candidates, LocalTime start, LocalTime end, Long ignoreId) {
        for (Exam e : candidates) {
            if (ignoreId != null && ignoreId.equals(e.getId())) continue;
            // overlap if start < existingEnd AND end > existingStart
            if (start.isBefore(e.getEndTime()) && end.isAfter(e.getStartTime())) {
                return true;
            }
        }
        return false;
    }
}
