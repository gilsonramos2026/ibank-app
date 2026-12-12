package com.ibank.controller;

import com.ibank.dto.common.response.MessageResponse;
import com.ibank.dto.message.response.UnreadCountResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.MessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "Notificacoes do banco e chat de suporte")
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    @Operation(summary = "Conversa completa (mais antigas primeiro)")
    public List<com.ibank.dto.message.response.MessageResponse> list(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return messageService.list(user.id());
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Quantidade de notificacoes nao lidas")
    public UnreadCountResponse unread(@AuthenticationPrincipal AuthenticatedUser user) {
        return new UnreadCountResponse(messageService.unreadCount(user.id()));
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Marca uma mensagem como lida")
    public MessageResponse read(@AuthenticationPrincipal AuthenticatedUser user,
                                @PathVariable Long id) {
        messageService.markRead(user.id(), id);
        return new MessageResponse("OK");
    }

    @PostMapping("/read-all")
    @Operation(summary = "Marca todas como lidas")
    public MessageResponse readAll(@AuthenticationPrincipal AuthenticatedUser user) {
        messageService.markAllRead(user.id());
        return new MessageResponse("OK");
    }
}
