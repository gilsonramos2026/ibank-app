package com.ibank.service;

import com.ibank.dto.user.request.ChangePasswordRequest;
import com.ibank.dto.user.request.UpdateLanguageRequest;
import com.ibank.dto.user.request.UpdateProfileRequest;
import com.ibank.dto.user.response.UserResponse;

public interface UserService {

    UserResponse me(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest  request);

    void changePassword(Long userId, ChangePasswordRequest request);

    UserResponse  updateLanguage(Long userId, UpdateLanguageRequest request);
}
