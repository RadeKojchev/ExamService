package com.university.exams.rest;

import com.university.exams.dto.exam.ExamDto;
import com.university.exams.dto.room.RoomAvailabilityDto;
import com.university.exams.service.ExamService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamQueryController {

    private final ExamService service;

    public ExamQueryController(ExamService service) {
        this.service = service;
    }

    // Existing: list by session
    @GetMapping("/by-session/{sessionId}")
    public List<ExamDto> bySession(@PathVariable Long sessionId) {
        return service.listBySession(sessionId);
    }

    // NEW: teacher agenda in date range
    @GetMapping("/by-teacher/{teacherId}")
    public List<ExamDto> teacherAgenda(
            @PathVariable Long teacherId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.teacherAgenda(teacherId, from, to);
    }

    // NEW: available rooms for a time window
    @GetMapping("/rooms/available")
    public List<RoomAvailabilityDto> roomsAvailable(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime end) {
        return service.roomsAvailable(date, start, end);
    }
}
