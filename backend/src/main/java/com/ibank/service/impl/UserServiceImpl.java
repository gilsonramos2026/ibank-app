package com.ibank.service.impl;

import com.ibank.domain.entity.User;
import com.ibank.dto.user.request.ChangePasswordRequest;
import com.ibank.dto.user.request.UpdateLanguageRequest;
import com.ibank.dto.user.request.UpdateProfileRequest;
import com.ibank.dto.user.response.UserResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.UserMapper;
import com.ibank.repository.UserRepository;
import com.ibank.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return UserMapper.toResponse(find(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = find(userId);
        user.setFullName(request.fullName().trim());
        user.setPhone(request.phone());
        user.setAvatarUrl(request.avatarUrl());
        return UserMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = find(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("A senha atual está incorreta.");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("A nova senha deve ser diferente da atual.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    @Override
    @Transactional
    public UserResponse updateLanguage(Long userId, UpdateLanguageRequest request) {
        User user = find(userId);
        user.setLanguage(request.language());
        return UserMapper.toResponse(user);
    }

    private User find(Long userId) {
        return userRepository.findById(userId).orElseThrow(
                () -> ApiException.notFound("Usuário não encontrado")
        );
    }
}
