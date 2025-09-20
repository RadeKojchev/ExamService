package com.university.exams.dto.exam;

import com.university.exams.domain.Exam;
import java.time.LocalDate;
import java.time.LocalTime;

public class ExamDto {
    public Long id;
    public Long sessionId;
    public String courseCode;
    public String teacherName;
    public String roomCode;
    public LocalDate date;
    public LocalTime startTime;
    public LocalTime endTime;
    public String type;

    public static ExamDto of(Exam e) {
        ExamDto d = new ExamDto();
        d.id = e.getId();
        d.sessionId = e.getSession().getId();
        d.courseCode = e.getCourse().getCode();
        d.teacherName = e.getTeacher().getFullName();
        d.roomCode = e.getRoom().getCode();
        d.date = e.getDate();
        d.startTime = e.getStartTime();
        d.endTime = e.getEndTime();
        d.type = e.getType().name();
        return d;
    }
}
