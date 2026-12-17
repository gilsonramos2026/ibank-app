package com.ibank.controller;

import com.ibank.dto.common.response.MessageResponse;
import com.ibank.dto.user.request.ChangePasswordRequest;
import com.ibank.dto.user.request.UpdateLanguageRequest;
import com.ibank.dto.user.request.UpdateProfileRequest;
import com.ibank.dto.user.response.UserResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Perfil, seguranca e preferencias do usuario logado")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Dados do usuario logado")
    public UserResponse me(@AuthenticationPrincipal AuthenticatedUser user) {
        return userService.me(user.id());
    }

    @PutMapping
    @Operation(summary = "Atualiza dados do perfil do usuario logado")
    public UserResponse updateProfile(@AuthenticationPrincipal AuthenticatedUser user,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(user.id(), request);
    }

    @PostMapping("/change-password")
    @Operation(summary = "Altera a senha informando a senha atual")
    public MessageResponse changePassword(@AuthenticationPrincipal AuthenticatedUser user,
                                          @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(user.id(), request);
        return new MessageResponse("Senha alterada com sucesso");
    }

    @PatchMapping("/language")
    @Operation(summary = "Define o idioma preferido (en, pt, es)")
    public UserResponse language(@AuthenticationPrincipal AuthenticatedUser user,
                                 @Valid @RequestBody UpdateLanguageRequest request) {
        return userService.updateLanguage(user.id(), request);
    }
}