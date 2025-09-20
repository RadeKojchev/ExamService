package com.university.exams.dto.teacher;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateTeacherRequest {
    @NotBlank @Size(max = 200)
    public String fullName;
}
