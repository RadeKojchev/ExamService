package com.university.exams.service;

import com.university.exams.domain.Room;
import com.university.exams.repository.ExamRepository;
import com.university.exams.repository.RoomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class RoomService {
    private final RoomRepository repo;
    private final ExamRepository exams;

    public RoomService(RoomRepository repo, ExamRepository exams) {
        this.repo = repo; this.exams = exams;
    }

    @Transactional
    public Long create(String code, Integer capacity) {
        if (repo.existsByCode(code)) throw new ResponseStatusException(HttpStatus.CONFLICT, "CODE_IN_USE");
        return repo.save(new Room(code, capacity)).getId();
    }

    @Transactional(readOnly = true)
    public List<Room> list() { return repo.findAll(); }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND");
        if (exams.existsByRoom_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "ROOM_IN_USE");
        repo.deleteById(id);
    }
}
