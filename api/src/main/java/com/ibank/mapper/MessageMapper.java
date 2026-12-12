package com.ibank.mapper;

import com.ibank.domain.entity.Message;
import com.ibank.dto.message.response.MessageResponse;

public final class MessageMapper {

    private MessageMapper() {
    }

    public static MessageResponse toResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getSender(),
                message.getTitle(),
                message.getBody(),
                message.isRead(),
                message.getCreatedAt()
        );
    }
}
