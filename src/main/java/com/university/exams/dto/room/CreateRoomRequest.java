package com.university.exams.dto.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateRoomRequest {
    @NotBlank @Size(max = 50)
    public String code;
    public Integer capacity;
}
