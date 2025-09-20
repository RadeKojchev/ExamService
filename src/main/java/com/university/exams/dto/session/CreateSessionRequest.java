package com.university.exams.dto.session;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class CreateSessionRequest {
    @NotBlank
    public String name;

    @NotNull
    public LocalDate startDate;

    @NotNull
    public LocalDate endDate;

    // if true, this session becomes the current one
    public boolean current = false;
}
