package com.university.exams.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "exams")
public class Exam {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false) private ExamSession session;
    @ManyToOne(optional = false) private Course course;
    @ManyToOne(optional = false) private Teacher teacher;
    @ManyToOne(optional = false) private Room room;

    @Column(nullable = false) private LocalDate date;
    @Column(nullable = false) private LocalTime startTime;
    @Column(nullable = false) private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false) private ExamType type;

    public Long getId() { return id; }
    public ExamSession getSession() { return session; }
    public void setSession(ExamSession session) { this.session = session; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public Teacher getTeacher() { return teacher; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    public ExamType getType() { return type; }
    public void setType(ExamType type) { this.type = type; }
}
