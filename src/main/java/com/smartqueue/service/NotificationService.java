package com.smartqueue.service;

import com.smartqueue.model.Token;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationService.class);

    public void notifyFiveMinutesRemaining(Token token) {
        LOGGER.info("Notification to {} ({}): Your turn in 5 minutes for token {}",
                token.getUser().getFullName(),
                token.getUser().getPhoneNumber(),
                token.getTokenId());
    }

    public void notifyNowServing(Token token) {
        LOGGER.info("Notification to {} ({}): Now serving your token {}",
                token.getUser().getFullName(),
                token.getUser().getPhoneNumber(),
                token.getTokenId());
    }
}
