package com.smartqueue.dto;

public class WaitTimeResponse {

    private String tokenId;
    private long usersAhead;
    private int estimatedWaitMinutes;

    public WaitTimeResponse(String tokenId, long usersAhead, int estimatedWaitMinutes) {
        this.tokenId = tokenId;
        this.usersAhead = usersAhead;
        this.estimatedWaitMinutes = estimatedWaitMinutes;
    }

    public String getTokenId() {
        return tokenId;
    }

    public long getUsersAhead() {
        return usersAhead;
    }

    public int getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }
}
