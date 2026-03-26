package com.smartqueue.repository;

import com.smartqueue.model.QueueCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface QueueCounterRepository extends JpaRepository<QueueCounter, Long> {

    Optional<QueueCounter> findByCode(String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select q from QueueCounter q where q.code = :code")
    Optional<QueueCounter> findByCodeForUpdate(@Param("code") String code);
}
