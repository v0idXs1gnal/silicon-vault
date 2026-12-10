package com.siliconvault.dto;

// Three outcomes for login attempts: success, invalid credentials, or account locked.
public record LoginResult(Status status, Long userId) {
    public enum Status {
        SUCCESS,
        INVALID_CREDENTIALS,
        LOCKED
    }
}