package com.smartqueue.dto;

import com.smartqueue.model.TokenStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateTokenStatusRequest {

    @NotNull
    private TokenStatus status;

    public TokenStatus getStatus() {
        return status;
    }

    public void setStatus(TokenStatus status) {
        this.status = status;
    }
}
