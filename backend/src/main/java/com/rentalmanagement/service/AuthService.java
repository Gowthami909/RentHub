package com.rentalmanagement.service;

import com.rentalmanagement.dto.request.*;
import com.rentalmanagement.dto.response.ApiResponse;
import com.rentalmanagement.dto.response.AuthResponse;
import com.rentalmanagement.dto.response.UserResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refreshToken(String refreshToken);
    ApiResponse<Void> forgotPassword(ForgotPasswordRequest request);
    ApiResponse<Void> resetPassword(ResetPasswordRequest request);
    ApiResponse<Void> changePassword(ChangePasswordRequest request);
    UserResponse updateProfile(UpdateProfileRequest request);
    UserResponse uploadProfilePicture(MultipartFile file);
    UserResponse getCurrentUserProfile();
}
