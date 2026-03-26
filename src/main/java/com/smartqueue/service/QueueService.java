package com.smartqueue.service;

import com.smartqueue.dto.QueueStatusResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.model.PriorityLevel;
import com.smartqueue.model.QueueCounter;
import com.smartqueue.model.Token;
import com.smartqueue.model.TokenStatus;
import com.smartqueue.repository.QueueCounterRepository;
import com.smartqueue.repository.TokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
public class QueueService {

    private static final Set<TokenStatus> ACTIVE_STATUSES = EnumSet.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.IN_PROGRESS);

    private final QueueCounterRepository queueCounterRepository;
    private final TokenRepository tokenRepository;

    public QueueService(QueueCounterRepository queueCounterRepository, TokenRepository tokenRepository) {
        this.queueCounterRepository = queueCounterRepository;
        this.tokenRepository = tokenRepository;
    }

    @Transactional(readOnly = true)
    public QueueStatusResponse getQueueStatus(String queueCode) {
        QueueCounter queueCounter = queueCounterRepository.findByCode(queueCode)
                .orElseThrow(() -> new ResourceNotFoundException("Queue not found: " + queueCode));

        List<Token> activeTokens = tokenRepository.findByQueueCounterAndStatusInOrderByCreatedAtAsc(queueCounter, ACTIVE_STATUSES);
        Token currentToken = activeTokens.stream()
                .filter(token -> token.getStatus() == TokenStatus.CALLED || token.getStatus() == TokenStatus.IN_PROGRESS)
                .findFirst()
                .orElse(null);

        List<TokenResponse> waitingTokens = activeTokens.stream()
                .filter(token -> token.getStatus() == TokenStatus.WAITING)
                .sorted(priorityComparator())
                .map(TokenResponse::from)
                .toList();

        // Refresh wait times dynamically so the dashboard reflects the current queue state.
        for (int index = 0; index < waitingTokens.size(); index++) {
            waitingTokens.get(index).setEstimatedWaitMinutes(index * queueCounter.getAverageServiceTimeMinutes());
        }

        QueueStatusResponse response = new QueueStatusResponse();
        response.setQueueCode(queueCounter.getCode());
        response.setDisplayName(queueCounter.getDisplayName());
        response.setCurrentServingNumber(queueCounter.getCurrentServingNumber());
        response.setAverageServiceTimeMinutes(queueCounter.getAverageServiceTimeMinutes());
        response.setCurrentToken(currentToken == null ? null : TokenResponse.from(currentToken));
        response.setWaitingTokens(waitingTokens);
        return response;
    }

    @Transactional
    public Token callNextToken(String queueCode) {
        QueueCounter queueCounter = queueCounterRepository.findByCodeForUpdate(queueCode)
                .orElseThrow(() -> new ResourceNotFoundException("Queue not found: " + queueCode));

        Token nextToken = nextWaitingToken(queueCounter);
        if (nextToken == null) {
            throw new ResourceNotFoundException("No waiting tokens available for queue: " + queueCode);
        }

        nextToken.setStatus(TokenStatus.CALLED);
        nextToken.setCalledAt(LocalDateTime.now());
        queueCounter.setCurrentServingNumber(nextToken.getQueueNumber());

        queueCounterRepository.save(queueCounter);
        return tokenRepository.save(nextToken);
    }

    private Token nextWaitingToken(QueueCounter queueCounter) {
        Token emergency = firstWaitingToken(queueCounter, Set.of(PriorityLevel.EMERGENCY));
        if (emergency != null) {
            return emergency;
        }

        Token vip = firstWaitingToken(queueCounter, Set.of(PriorityLevel.VIP));
        if (vip != null) {
            return vip;
        }

        return firstWaitingToken(queueCounter, Set.of(PriorityLevel.NORMAL));
    }

    private Token firstWaitingToken(QueueCounter queueCounter, Set<PriorityLevel> priorities) {
        List<Token> tokens = tokenRepository.findByQueueCounterAndStatusAndPriorityInOrderByCreatedAtAsc(
                queueCounter,
                TokenStatus.WAITING,
                priorities
        );
        return tokens.isEmpty() ? null : tokens.get(0);
    }

    private Comparator<Token> priorityComparator() {
        return Comparator
                .comparingInt((Token token) -> priorityRank(token.getPriority()))
                .reversed()
                .thenComparing(Token::getCreatedAt);
    }

    private int priorityRank(PriorityLevel priorityLevel) {
        return switch (priorityLevel) {
            case NORMAL -> 1;
            case VIP -> 2;
            case EMERGENCY -> 3;
        };
    }
}
