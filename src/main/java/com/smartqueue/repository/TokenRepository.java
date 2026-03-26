package com.smartqueue.repository;

import com.smartqueue.model.PriorityLevel;
import com.smartqueue.model.QueueCounter;
import com.smartqueue.model.Token;
import com.smartqueue.model.TokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenId(String tokenId);

    List<Token> findByQueueCounterAndStatusInOrderByCreatedAtAsc(QueueCounter queueCounter, Collection<TokenStatus> statuses);

    List<Token> findByQueueCounterAndStatusAndPriorityInOrderByCreatedAtAsc(
            QueueCounter queueCounter,
            TokenStatus status,
            Collection<PriorityLevel> priorities
    );

    long countByQueueCounterAndStatusInAndPriorityInAndCreatedAtLessThan(
            QueueCounter queueCounter,
            Collection<TokenStatus> statuses,
            Collection<PriorityLevel> priorities,
            LocalDateTime createdAt
    );

    long countByQueueCounterAndStatusInAndCreatedAtLessThan(
            QueueCounter queueCounter,
            Collection<TokenStatus> statuses,
            LocalDateTime createdAt
    );

    long countByQueueCounterAndStatusInAndPriorityIn(
            QueueCounter queueCounter,
            Collection<TokenStatus> statuses,
            Collection<PriorityLevel> priorities
    );

    long countByQueueCounterAndStatusIn(QueueCounter queueCounter, Collection<TokenStatus> statuses);
}
