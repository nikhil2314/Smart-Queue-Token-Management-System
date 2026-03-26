package com.smartqueue.controller;

import com.smartqueue.dto.CreateTokenRequest;
import com.smartqueue.dto.TokenResponse;
import com.smartqueue.dto.UpdateTokenStatusRequest;
import com.smartqueue.dto.WaitTimeResponse;
import com.smartqueue.service.TokenService;
import com.smartqueue.service.WaitTimeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tokens")
public class TokenController {

    private final TokenService tokenService;
    private final WaitTimeService waitTimeService;

    public TokenController(TokenService tokenService, WaitTimeService waitTimeService) {
        this.tokenService = tokenService;
        this.waitTimeService = waitTimeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TokenResponse createToken(@Valid @RequestBody CreateTokenRequest request) {
        return tokenService.createToken(request);
    }

    @GetMapping("/{tokenId}")
    public TokenResponse getToken(@PathVariable String tokenId) {
        return tokenService.getToken(tokenId);
    }

    @GetMapping("/{tokenId}/wait-time")
    public WaitTimeResponse getWaitTime(@PathVariable String tokenId) {
        return waitTimeService.getWaitTime(tokenId);
    }

    @PatchMapping("/{tokenId}/status")
    public TokenResponse updateTokenStatus(@PathVariable String tokenId, @Valid @RequestBody UpdateTokenStatusRequest request) {
        return tokenService.updateStatus(tokenId, request.getStatus());
    }

    @DeleteMapping("/{tokenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteToken(@PathVariable String tokenId) {
        tokenService.deleteToken(tokenId);
    }
}
