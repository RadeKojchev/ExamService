package com.university.exams.service;

import com.university.exams.domain.Course;
import com.university.exams.domain.Exam;
import com.university.exams.domain.ExamSession;
import com.university.exams.domain.ExamType;
import com.university.exams.domain.Room;
import com.university.exams.domain.Teacher;
import com.university.exams.dto.exam.CreateExamRequest;
import com.university.exams.dto.exam.ExamDto;
import com.university.exams.dto.exam.UpdateExamRequest;
import com.university.exams.repository.CourseRepository;
import com.university.exams.repository.ExamRepository;
import com.university.exams.repository.ExamSessionRepository;
import com.university.exams.repository.RoomRepository;
import com.university.exams.repository.TeacherRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.LocalTime;
import com.university.exams.dto.room.RoomAvailabilityDto;
import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepo;
    private final ExamSessionRepository sessionRepo;
    private final CourseRepository courseRepo;
    private final TeacherRepository teacherRepo;
    private final RoomRepository roomRepo;
    private final ConflictService conflicts;

    public ExamService(ExamRepository examRepo,
                       ExamSessionRepository sessionRepo,
                       CourseRepository courseRepo,
                       TeacherRepository teacherRepo,
                       RoomRepository roomRepo,
                       ConflictService conflicts) {
        this.examRepo = examRepo;
        this.sessionRepo = sessionRepo;
        this.courseRepo = courseRepo;
        this.teacherRepo = teacherRepo;
        this.roomRepo = roomRepo;
        this.conflicts = conflicts;
    }

    @Transactional
    public Long create(CreateExamRequest req) {
        if (req.startTime == null || req.endTime == null || !req.endTime.isAfter(req.startTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "END_BEFORE_START");
        }

        ExamSession session = sessionRepo.findById(req.sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "SESSION_NOT_FOUND"));
        Course course = courseRepo.findById(req.courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND"));
        Teacher teacher = teacherRepo.findById(req.teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "TEACHER_NOT_FOUND"));
        Room room = roomRepo.findById(req.roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND"));

        // conflict checks (new exam → ignoreExamId = null)
        if (conflicts.hasRoomConflict(room.getId(), req.date, req.startTime, req.endTime, null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ROOM_CONFLICT");
        }
        if (conflicts.hasTeacherConflict(teacher.getId(), req.date, req.startTime, req.endTime, null)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "TEACHER_CONFLICT");
        }

        Exam exam = new Exam();
        exam.setSession(session);
        exam.setCourse(course);
        exam.setTeacher(teacher);
        exam.setRoom(room);
        exam.setDate(req.date);
        exam.setStartTime(req.startTime);
        exam.setEndTime(req.endTime);
        exam.setType(ExamType.valueOf(req.type.toUpperCase()));

        return examRepo.save(exam).getId();
    }

    @Transactional(readOnly = true)
    public List<ExamDto> listBySession(Long sessionId) {
        return examRepo.findBySessionId(sessionId).stream().map(ExamDto::of).toList();
    }

    @Transactional
    public void update(Long id, UpdateExamRequest req) {
        Exam exam = examRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "EXAM_NOT_FOUND"));

        if (req.startTime == null || req.endTime == null || !req.endTime.isAfter(req.startTime)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "END_BEFORE_START");
        }

        Course course = courseRepo.findById(req.courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "COURSE_NOT_FOUND"));
        Teacher teacher = teacherRepo.findById(req.teacherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "TEACHER_NOT_FOUND"));
        Room room = roomRepo.findById(req.roomId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "ROOM_NOT_FOUND"));

        // conflict checks, **ignoring this exam's own id**
        if (conflicts.hasRoomConflict(room.getId(), req.date, req.startTime, req.endTime, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ROOM_CONFLICT");
        }
        if (conflicts.hasTeacherConflict(teacher.getId(), req.date, req.startTime, req.endTime, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "TEACHER_CONFLICT");
        }

        exam.setCourse(course);
        exam.setTeacher(teacher);
        exam.setRoom(room);
        exam.setDate(req.date);
        exam.setStartTime(req.startTime);
        exam.setEndTime(req.endTime);
        exam.setType(ExamType.valueOf(req.type.toUpperCase()));

        examRepo.save(exam);
    }

    @Transactional
    public void delete(Long id) {
        if (!examRepo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "EXAM_NOT_FOUND");
        }
        examRepo.deleteById(id);
    }
    @Transactional(readOnly = true)
    public List<ExamDto> teacherAgenda(Long teacherId, LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "BAD_DATE_RANGE");
        }
        return examRepo.findByTeacherIdAndDateBetween(teacherId, from, to).stream()
                .map(ExamDto::of)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RoomAvailabilityDto> roomsAvailable(LocalDate date, LocalTime start, LocalTime end) {
        if (date == null || start == null || end == null || !end.isAfter(start)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "END_BEFORE_START");
        }
        return roomRepo.findAll().stream()
                .filter(r -> !conflicts.hasRoomConflict(r.getId(), date, start, end, null))
                .map(RoomAvailabilityDto::of)
                .toList();
    }
}
