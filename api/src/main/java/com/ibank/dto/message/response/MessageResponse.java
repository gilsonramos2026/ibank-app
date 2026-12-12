package com.ibank.dto.message.response;

import com.ibank.domain.enums.MessageSender;

import java.time.Instant;

public record MessageResponse(
        Long id,
        MessageSender sender,
        String title,
        String body,
        boolean read,
        Instant createdAt
) {}
