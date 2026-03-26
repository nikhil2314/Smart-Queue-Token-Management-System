package com.smartqueue.controller;

import com.smartqueue.dto.QueueStatusResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.dto.UpdateTokenStatusRequest;
import com.smartqueue.service.QueueService;
import com.smartqueue.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final QueueService queueService;
    private final TokenService tokenService;

    public AdminController(QueueService queueService, TokenService tokenService) {
        this.queueService = queueService;
        this.tokenService = tokenService;
    }

    @GetMapping("/queues/{queueCode}")
    public QueueStatusResponse viewQueue(@PathVariable String queueCode) {
        return queueService.getQueueStatus(queueCode);
    }

    @PatchMapping("/tokens/{tokenId}")
    public TokenResponse updateTokenStatus(@PathVariable String tokenId, @Valid @RequestBody UpdateTokenStatusRequest request) {
        return tokenService.updateStatus(tokenId, request.getStatus());
    }

    @DeleteMapping("/tokens/{tokenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeToken(@PathVariable String tokenId) {
        tokenService.deleteToken(tokenId);
    }
}
