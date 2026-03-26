package com.smartqueue.dto;

import com.smartqueue.model.PriorityLevel;
import com.smartqueue.model.Token;
import com.smartqueue.model.TokenStatus;

import java.time.LocalDateTime;

public class TokenResponse {

    private String tokenId;
    private Integer queueNumber;
    private String queueCode;
    private PriorityLevel priority;
    private TokenStatus status;
    private Integer estimatedWaitMinutes;
    private String userName;
    private LocalDateTime createdAt;

    public static TokenResponse from(Token token) {
        TokenResponse response = new TokenResponse();
        response.setTokenId(token.getTokenId());
        response.setQueueNumber(token.getQueueNumber());
        response.setQueueCode(token.getQueueCounter().getCode());
        response.setPriority(token.getPriority());
        response.setStatus(token.getStatus());
        response.setEstimatedWaitMinutes(token.getEstimatedWaitMinutes());
        response.setUserName(token.getUser().getFullName());
        response.setCreatedAt(token.getCreatedAt());
        return response;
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

    public String getQueueCode() {
        return queueCode;
    }

    public void setQueueCode(String queueCode) {
        this.queueCode = queueCode;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority;
    }

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }

    public Integer getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }

    public void setEstimatedWaitMinutes(Integer estimatedWaitMinutes) {
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
