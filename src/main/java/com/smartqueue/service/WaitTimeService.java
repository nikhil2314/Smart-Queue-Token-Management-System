package com.smartqueue.service;

import com.smartqueue.dto.WaitTimeResponse;
import com.smartqueue.exception.ResourceNotFoundException;
import com.smartqueue.model.PriorityLevel;
import com.smartqueue.model.Token;
import com.smartqueue.model.TokenStatus;
import com.smartqueue.repository.TokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;

@Service
public class WaitTimeService {

    private static final Set<TokenStatus> ACTIVE_STATUSES = EnumSet.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.IN_PROGRESS);

    private final TokenRepository tokenRepository;

    public WaitTimeService(TokenRepository tokenRepository) {
        this.tokenRepository = tokenRepository;
    }

    @Transactional(readOnly = true)
    public WaitTimeResponse getWaitTime(String tokenId) {
        Token token = tokenRepository.findByTokenId(tokenId)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found: " + tokenId));

        if (!ACTIVE_STATUSES.contains(token.getStatus())) {
            return new WaitTimeResponse(tokenId, 0, 0);
        }

        long usersAhead = switch (token.getPriority()) {
            case EMERGENCY -> tokenRepository.countByQueueCounterAndStatusInAndPriorityInAndCreatedAtLessThan(
                    token.getQueueCounter(), ACTIVE_STATUSES, Set.of(PriorityLevel.EMERGENCY), token.getCreatedAt());
            case VIP -> tokenRepository.countByQueueCounterAndStatusInAndPriorityInAndCreatedAtLessThan(
                            token.getQueueCounter(), ACTIVE_STATUSES, Set.of(PriorityLevel.EMERGENCY), token.getCreatedAt())
                    + tokenRepository.countByQueueCounterAndStatusInAndPriorityInAndCreatedAtLessThan(
                            token.getQueueCounter(), ACTIVE_STATUSES, Set.of(PriorityLevel.VIP), token.getCreatedAt());
            case NORMAL -> tokenRepository.countByQueueCounterAndStatusInAndCreatedAtLessThan(
                    token.getQueueCounter(), ACTIVE_STATUSES, token.getCreatedAt());
        };

        int estimatedMinutes = Math.toIntExact(usersAhead * token.getQueueCounter().getAverageServiceTimeMinutes());
        return new WaitTimeResponse(tokenId, usersAhead, estimatedMinutes);
    }
}
