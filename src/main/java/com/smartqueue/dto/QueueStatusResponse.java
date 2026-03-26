package com.smartqueue.dto;

import java.util.List;

public class QueueStatusResponse {

    private String queueCode;
    private String displayName;
    private Integer currentServingNumber;
    private Integer averageServiceTimeMinutes;
    private List<TokenResponse> waitingTokens;
    private TokenResponse currentToken;

    public String getQueueCode() {
        return queueCode;
    }

    public void setQueueCode(String queueCode) {
        this.queueCode = queueCode;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Integer getCurrentServingNumber() {
        return currentServingNumber;
    }

    public void setCurrentServingNumber(Integer currentServingNumber) {
        this.currentServingNumber = currentServingNumber;
    }

    public Integer getAverageServiceTimeMinutes() {
        return averageServiceTimeMinutes;
    }

    public void setAverageServiceTimeMinutes(Integer averageServiceTimeMinutes) {
        this.averageServiceTimeMinutes = averageServiceTimeMinutes;
    }

    public List<TokenResponse> getWaitingTokens() {
        return waitingTokens;
    }

    public void setWaitingTokens(List<TokenResponse> waitingTokens) {
        this.waitingTokens = waitingTokens;
    }

    public TokenResponse getCurrentToken() {
        return currentToken;
    }

    public void setCurrentToken(TokenResponse currentToken) {
        this.currentToken = currentToken;
    }
}
