package com.university.exams.dto.exam;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

public class CreateExamRequest {
    @NotNull public Long sessionId;
    @NotNull public Long courseId;
    @NotNull public Long teacherId;
    @NotNull public Long roomId;

    @NotNull public LocalDate date;
    @NotNull public LocalTime startTime;
    @NotNull public LocalTime endTime;

    @NotBlank public String type; // "EXAM" or "COLLOQUIUM"
}
