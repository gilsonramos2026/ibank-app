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

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> list(Long userId) {
        return messageRepository.findByUserIdOrderByCreatedAtAscIdAsc(userId)
                .stream()
                .map(MessageMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<MessageResponse> send(Long userId, String body) {
        User user = userRepository.getReferenceById(userId);
        Message mine = messageRepository.save(Message.builder()
                .user(user)
                .sender(MessageSender.USER)
                .body(body.trim())
                .read(true)
                .build());
        Message reply = messageRepository.save(Message.builder()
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
        Message message = messageRepository.findByIdAndUserId(messageId, userId)
                .orElseThrow(() -> ApiException.notFound("Mensagem não encontrada"));
        message.setRead(true);
    }

    @Override
    @Transactional
    public int markAllRead(Long userId) {
        return messageRepository.markAllRead(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return messageRepository.countByUserIdAndSenderAndReadFalse(userId, MessageSender.BANK);
    }

    @Override
    @Transactional
    public void notifyUser(Long userId, String title, String body) {
        messageRepository.save(Message.builder()
                .user(userRepository.getReferenceById(userId))
                .sender(MessageSender.BANK)
                .title(title)
                .body(body)
                .build());
    }

    private String autoReply(String text) {
        String t = text.toLowerCase();
        if (t.contains("card") || t.contains("cartao") || t.contains("cartão")) {
            return "Voce pode bloquear ou desbloquear qualquer cartao na hora em Cartoes. Se foi perdido ou roubado, bloqueie agora e emitiremos um novo.";
        }
        if (t.contains("transfer") || t.contains("transferencia") || t.contains("transferência")) {
            return "As transferencias sao confirmadas com um codigo de uso unico. Transferencias para outros bancos podem ter uma pequena tarifa e levar alguns minutos.";
        }
        if (t.contains("password") || t.contains("senha")) {
            return "Voce pode alterar sua senha em Configuracoes > Seguranca ou usar 'Esqueci a senha' na tela de login.";
        }
        if (t.contains("limit") || t.contains("limite")) {
            return "Seu limite por transferencia aparece na tela de Transferencia. Fale com uma agencia para solicitar um limite maior.";
        }
        return "Obrigado por entrar em contato! Um atendente respondera em breve. Enquanto isso, veja os topicos de Ajuda em Configuracoes.";
    }
}