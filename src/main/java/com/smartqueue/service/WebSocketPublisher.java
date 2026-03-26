package com.smartqueue.service;

import com.smartqueue.dto.QueueStatusResponse;
import com.smartqueue.dto.QueueUpdateMessage;
import com.smartqueue.dto.TokenResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WebSocketPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publishQueueUpdate(String queueCode, QueueUpdateMessage message, QueueStatusResponse queueStatus) {
        messagingTemplate.convertAndSend("/topic/queues/" + queueCode + "/events", message);
        messagingTemplate.convertAndSend("/topic/queues/" + queueCode + "/status", queueStatus);
    }

    public void publishTokenUpdate(String tokenId, TokenResponse tokenResponse) {
        messagingTemplate.convertAndSend("/topic/tokens/" + tokenId, tokenResponse);
    }
}
