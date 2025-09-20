package com.university.exams.repository;

import com.university.exams.domain.ExamSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExamSessionRepository extends JpaRepository<ExamSession, Long> {

    Optional<ExamSession> findByIsCurrentTrue();

    // set all sessions' isCurrent=false (to keep only one current)
    @Modifying
    @Query("update ExamSession s set s.isCurrent=false where s.isCurrent=true")
    int clearCurrent();
}
