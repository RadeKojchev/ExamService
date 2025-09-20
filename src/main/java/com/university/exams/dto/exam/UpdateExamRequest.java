package com.university.exams.dto.exam;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public class UpdateExamRequest {
    @NotNull public Long courseId;
    @NotNull public Long teacherId;
    @NotNull public Long roomId;
    @NotNull public LocalDate date;
    @NotNull public LocalTime startTime;
    @NotNull public LocalTime endTime;
    @NotNull public String type; // "EXAM" or "COLLOQUIUM"
}
