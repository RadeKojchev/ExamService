package com.university.exams.dto.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateCourseRequest {
    @NotBlank @Size(max = 20)
    public String code;

    @NotBlank @Size(max = 200)
    public String name;
}
