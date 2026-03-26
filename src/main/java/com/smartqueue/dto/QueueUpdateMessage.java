package com.smartqueue.dto;

import com.smartqueue.model.TokenStatus;

public class QueueUpdateMessage {

    private String eventType;
    private String queueCode;
    private String tokenId;
    private Integer queueNumber;
    private TokenStatus status;
    private String message;

    public QueueUpdateMessage() {
    }

    public QueueUpdateMessage(String eventType, String queueCode, String tokenId, Integer queueNumber, TokenStatus status, String message) {
        this.eventType = eventType;
        this.queueCode = queueCode;
        this.tokenId = tokenId;
        this.queueNumber = queueNumber;
        this.status = status;
        this.message = message;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getQueueCode() {
        return queueCode;
    }

    public void setQueueCode(String queueCode) {
        this.queueCode = queueCode;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public Integer getQueueNumber() {
        return queueNumber;
    }

    public void setQueueNumber(Integer queueNumber) {
        this.queueNumber = queueNumber;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
