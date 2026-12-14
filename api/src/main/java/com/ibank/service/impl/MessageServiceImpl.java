package com.ibank.service.impl;

import com.ibank.domain.entity.Message;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.MessageSender;
import com.ibank.dto.message.response.MessageResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.MessageMapper;
import com.ibank.repository.MessageRepository;
import com.ibank.repository.UserRepository;
import com.ibank.service.MessageService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messages;
    private final UserRepository users;

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> list(Long userId) {
        return messages.findByUserIdOrderByCreatedAtAscIdAsc(userId)
                .stream()
                .map(MessageMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<MessageResponse> send(Long userId, String body) {
        User user = users.getReferenceById(userId);
        Message mine = messages.save(Message.builder()
                .user(user)
                .sender(MessageSender.USER)
                .body(body.trim())
                .read(true)
                .build());
        Message reply = messages.save(Message.builder()
                .user(user)
                .sender(MessageSender.BANK)
                .title("iBank Support")
                .body(autoReply(body))
                .read(true)
                .build());
        return List.of(MessageMapper.toResponse(mine), MessageMapper.toResponse(reply));
    }

    @Override
    @Transactional
    public void markRead(Long userId, Long messageId) {
        Message m = messages.findByIdAndUserId(messageId, userId)
                .orElseThrow(() -> ApiException.notFound("Message not found"));
        m.setRead(true);
    }

    @Override
    @Transactional
    public int markAllRead(Long userId) {
        return messages.markAllRead(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return messages.countByUserIdAndSenderAndReadFalse(userId, MessageSender.BANK);
    }

    @Override
    @Transactional
    public void notifyUser(Long userId, String title, String body) {
        messages.save(Message.builder()
                .user(users.getReferenceById(userId))
                .sender(MessageSender.BANK)
                .title(title)
                .body(body)
                .build());
    }

    private String autoReply(String text) {
        String t = text.toLowerCase();
        if (t.contains("card") || t.contains("cartão") || t.contains("cartao")) {
            return "Você pode bloquear ou desbloquear qualquer cartão instantaneamente em Cartões. Se foi perdido ou roubado, bloqueie agora e emitiremos um novo.";
        }
        if (t.contains("transfer") || t.contains("transferência") || t.contains("transferencia")) {
            return "As transferências são confirmadas com um código de uso único. Transferências para outros bancos podem ter taxa e levar alguns minutos.";
        }
        if (t.contains("password") || t.contains("senha")) {
            return "Você pode alterar a sua senha em Configurações > Segurança ou usar 'Esqueci a senha' na tela de login.";
        }
        if (t.contains("limit") || t.contains("limite")) {
            return "O seu limite por transferência é exibido na tela de Transferência. Fale com o suporte para solicitar um limite maior.";
        }
        return "Obrigado por entrar em contato! Um atendente responderá em breve. Enquanto isso, veja os tópicos de ajuda em Configurações.";
    }
}