package org.example.wallet.dto.response;

public record ErrorResponse(
        int status,
        String code,
        String message
) {}
