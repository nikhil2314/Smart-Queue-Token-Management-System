package com.smartqueue.controller;

import com.smartqueue.dto.QueueStatusResponse;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.service.QueueService;
import com.smartqueue.service.TokenService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/queues")
public class QueueController {

    private final QueueService queueService;
    private final TokenService tokenService;

    public QueueController(QueueService queueService, TokenService tokenService) {
        this.queueService = queueService;
        this.tokenService = tokenService;
    }

    @GetMapping("/{queueCode}/status")
    public QueueStatusResponse getQueueStatus(@PathVariable String queueCode) {
        return queueService.getQueueStatus(queueCode);
    }

    @PostMapping("/{queueCode}/next")
    public TokenResponse callNext(@PathVariable String queueCode) {
        return tokenService.callNext(queueCode);
    }
}
