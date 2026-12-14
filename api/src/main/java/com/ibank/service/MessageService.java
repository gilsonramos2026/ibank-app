package com.ibank.service;

import com.ibank.dto.message.response.MessageResponse;

import java.util.List;

public interface MessageService {

    List<MessageResponse> list(Long userId);

    /** Salva a mensagem do usuario e gera a resposta automatica do banco. */
    List<MessageResponse> send(Long userId, String body);

    void markRead(Long userId, Long messageId);

    int markAllRead(Long userId);

    long unreadCount(Long userId);

    /** Notificacao interna enviada pelo banco (usada por outros services). */
    void notifyUser(Long userId, String title, String body);

}
