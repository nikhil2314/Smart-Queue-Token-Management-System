package com.smartqueue.service;

import com.smartqueue.dto.CreateTokenRequest;
import com.smartqueue.dto.QueueStatusResponse;
import com.smartqueue.dto.QueueUpdateMessage;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.model.PriorityLevel;
import com.smartqueue.model.QueueCounter;
import com.smartqueue.model.Token;
import com.smartqueue.model.TokenStatus;
import com.smartqueue.model.User;
import com.smartqueue.repository.QueueCounterRepository;
import com.smartqueue.repository.TokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;

@Service
public class TokenService {

    private static final Set<TokenStatus> ACTIVE_STATUSES = EnumSet.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.IN_PROGRESS);

    private final QueueCounterRepository queueCounterRepository;
    private final TokenRepository tokenRepository;
    private final UserService userService;
    private final QueueService queueService;
    private final WebSocketPublisher webSocketPublisher;
    private final NotificationService notificationService;

    public TokenService(
            QueueCounterRepository queueCounterRepository,
            TokenRepository tokenRepository,
            UserService userService,
            QueueService queueService,
            WebSocketPublisher webSocketPublisher,
            NotificationService notificationService
    ) {
        this.queueCounterRepository = queueCounterRepository;
        this.tokenRepository = tokenRepository;
        this.userService = userService;
        this.queueService = queueService;
        this.webSocketPublisher = webSocketPublisher;
        this.notificationService = notificationService;
    }

    @Transactional
    public TokenResponse createToken(CreateTokenRequest request) {
        QueueCounter queueCounter = queueCounterRepository.findByCodeForUpdate(request.getQueueCode())
                .orElseThrow(() -> new ResourceNotFoundException("Queue not found: " + request.getQueueCode()));

        User user = userService.findOrCreate(request);

        Token token = new Token();
        token.setTokenId(generateTokenId(queueCounter.getCode(), request.getPriority(), queueCounter.getNextQueueNumber()));
        token.setQueueNumber(queueCounter.getNextQueueNumber());
        token.setPriority(request.getPriority());
        token.setStatus(TokenStatus.WAITING);
        token.setCreatedAt(LocalDateTime.now());
        token.setUser(user);
        token.setQueueCounter(queueCounter);
        token.setEstimatedWaitMinutes(estimateWaitMinutes(queueCounter, request.getPriority()));

        queueCounter.setNextQueueNumber(queueCounter.getNextQueueNumber() + 1);

        tokenRepository.save(token);
        queueCounterRepository.save(queueCounter);

        TokenResponse response = TokenResponse.from(token);
        publishQueueEvent(queueCounter.getCode(), response, "TOKEN_CREATED", "New token added to queue");
        if (response.getEstimatedWaitMinutes() <= 5) {
            notificationService.notifyFiveMinutesRemaining(token);
        }
        return response;
    }

    @Transactional(readOnly = true)
    public TokenResponse getToken(String tokenId) {
        Token token = tokenRepository.findByTokenId(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found: " + tokenId));
        return TokenResponse.from(token);
    }

    @Transactional
    public TokenResponse updateStatus(String tokenId, TokenStatus status) {
        Token token = tokenRepository.findByTokenId(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found: " + tokenId));

        token.setStatus(status);
        if (status == TokenStatus.CALLED || status == TokenStatus.IN_PROGRESS) {
            token.setCalledAt(LocalDateTime.now());
        }
        if (status == TokenStatus.COMPLETED || status == TokenStatus.CANCELLED) {
            token.setCompletedAt(LocalDateTime.now());
        }

        tokenRepository.save(token);
        TokenResponse response = TokenResponse.from(token);
        publishQueueEvent(token.getQueueCounter().getCode(), response, "TOKEN_STATUS_UPDATED", "Token status changed");

        if (status == TokenStatus.CALLED) {
            notificationService.notifyNowServing(token);
        }
        maybeNotifyUpcomingToken(token.getQueueCounter().getCode(), tokenId);
        return response;
    }

    @Transactional
    public void deleteToken(String tokenId) {
        Token token = tokenRepository.findByTokenId(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found: " + tokenId));
        String queueCode = token.getQueueCounter().getCode();
        tokenRepository.delete(token);
        publishQueueEvent(queueCode, null, "TOKEN_REMOVED", "Token removed from queue");
        maybeNotifyUpcomingToken(queueCode, tokenId);
    }

    @Transactional
    public TokenResponse callNext(String queueCode) {
        Token token = queueService.callNextToken(queueCode);
        notificationService.notifyNowServing(token);
        TokenResponse response = TokenResponse.from(token);
        publishQueueEvent(queueCode, response, "QUEUE_MOVED", "Queue moved to next token");
        maybeNotifyUpcomingToken(queueCode, token.getTokenId());
        return response;
    }

    private int estimateWaitMinutes(QueueCounter queueCounter, PriorityLevel priorityLevel) {
        long usersAhead = switch (priorityLevel) {
            case EMERGENCY -> tokenRepository.countByQueueCounterAndStatusInAndPriorityIn(
                    queueCounter, ACTIVE_STATUSES, Set.of(PriorityLevel.EMERGENCY));
            case VIP -> tokenRepository.countByQueueCounterAndStatusInAndPriorityIn(
                    queueCounter, ACTIVE_STATUSES, Set.of(PriorityLevel.EMERGENCY, PriorityLevel.VIP));
            case NORMAL -> tokenRepository.countByQueueCounterAndStatusIn(queueCounter, ACTIVE_STATUSES);
        };
        return Math.toIntExact(usersAhead * queueCounter.getAverageServiceTimeMinutes());
    }

    private String generateTokenId(String queueCode, PriorityLevel priorityLevel, int queueNumber) {
        String priorityCode = switch (priorityLevel) {
            case NORMAL -> "N";
            case VIP -> "V";
            case EMERGENCY -> "E";
        };
        return queueCode + "-" + priorityCode + "-" + String.format("%04d", queueNumber);
    }

    private void publishQueueEvent(String queueCode, TokenResponse tokenResponse, String eventType, String message) {
        QueueStatusResponse queueStatus = queueService.getQueueStatus(queueCode);
        QueueUpdateMessage updateMessage = new QueueUpdateMessage(
                eventType,
                queueCode,
                tokenResponse == null ? null : tokenResponse.getTokenId(),
                tokenResponse == null ? null : tokenResponse.getQueueNumber(),
                tokenResponse == null ? null : tokenResponse.getStatus(),
                message
        );
        webSocketPublisher.publishQueueUpdate(queueCode, updateMessage, queueStatus);
        if (tokenResponse != null) {
            webSocketPublisher.publishTokenUpdate(tokenResponse.getTokenId(), tokenResponse);
        }
    }

    private void maybeNotifyUpcomingToken(String queueCode, String currentTokenId) {
        QueueStatusResponse queueStatus = queueService.getQueueStatus(queueCode);
        if (queueStatus.getWaitingTokens() == null) {
            return;
        }

        queueStatus.getWaitingTokens().stream()
                .filter(token -> token.getEstimatedWaitMinutes() <= 5)
                .filter(token -> !token.getTokenId().equals(currentTokenId))
                .findFirst()
                .flatMap(token -> tokenRepository.findByTokenId(token.getTokenId()))
                .ifPresent(notificationService::notifyFiveMinutesRemaining);
    }
}
