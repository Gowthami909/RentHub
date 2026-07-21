package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.RoleName;
import com.rentalmanagement.dto.request.*;
import com.rentalmanagement.dto.response.ApiResponse;
import com.rentalmanagement.dto.response.AuthResponse;
import com.rentalmanagement.dto.response.UserResponse;
import com.rentalmanagement.entity.*;
import com.rentalmanagement.exception.BadRequestException;
import com.rentalmanagement.exception.DuplicateResourceException;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.repository.*;
import com.rentalmanagement.security.JwtTokenProvider;
import com.rentalmanagement.security.UserDetailsImpl;
import com.rentalmanagement.service.AuthService;
import com.rentalmanagement.service.NotificationService;
import com.rentalmanagement.util.FileStorageUtil;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ProviderRepository providerRepository;
    private final CustomerRepository customerRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageUtil fileStorageUtil;
    private final SecurityUtil securityUtil;
    private final NotificationService notificationService;

    public AuthServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
                           ProviderRepository providerRepository, CustomerRepository customerRepository,
                           AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider,
                           PasswordEncoder passwordEncoder, FileStorageUtil fileStorageUtil,
                           SecurityUtil securityUtil, NotificationService notificationService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.providerRepository = providerRepository;
        this.customerRepository = customerRepository;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageUtil = fileStorageUtil;
        this.securityUtil = securityUtil;
        this.notificationService = notificationService;
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail()))
            throw new DuplicateResourceException("Email already registered: " + request.getEmail());
        if (userRepository.existsByPhone(request.getPhone()))
            throw new DuplicateResourceException("Phone number already registered");

        RoleName roleName = RoleName.valueOf("ROLE_" + request.getRole().toUpperCase());
        Role role = roleRepository.findByName(roleName)
            .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        User user = User.builder()
            .fullName(request.getFullName())
            .email(request.getEmail())
            .phone(request.getPhone())
            .password(passwordEncoder.encode(request.getPassword()))
            .roles(Set.of(role))
            .build();
        user = userRepository.save(user);

        if (roleName == RoleName.ROLE_PROVIDER) {
            Provider provider = Provider.builder().user(user)
                .city(request.getCity()).state(request.getState()).pincode(request.getPincode())
                .businessAddress(request.getAddress()).build();
            providerRepository.save(provider);
            notificationService.notifyAdmins("New Provider Registered",
                user.getFullName() + " has registered as a provider.");
        } else {
            Customer customer = Customer.builder().user(user)
                .address(request.getAddress()).city(request.getCity())
                .state(request.getState()).pincode(request.getPincode()).build();
            customerRepository.save(customer);
            notificationService.notifyAdmins("New Customer Registered",
                user.getFullName() + " has registered as a customer.");
        }

        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        return buildAuthResponse(authentication, user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userDetails.getId()));
        return buildAuthResponse(authentication, user);
    }

    @Override
    public AuthResponse refreshToken(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken))
            throw new BadRequestException("Invalid or expired refresh token");
        String email = jwtTokenProvider.getEmailFromToken(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        String newAccessToken = jwtTokenProvider.generateTokenFromEmail(email);
        return AuthResponse.builder()
            .accessToken(newAccessToken).refreshToken(refreshToken)
            .tokenType("Bearer").userId(user.getId()).fullName(user.getFullName())
            .email(user.getEmail()).roles(getRoleNames(user)).build();
    }

    @Override
    public ApiResponse<Void> forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new ResourceNotFoundException("No account found with email: " + request.getEmail()));
        String token = String.format("%06d", new Random().nextInt(999999));
        user.setResetPasswordToken(token);
        user.setResetPasswordExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);
        // In production, send email with token
        return ApiResponse.success("Password reset token sent to your email");
    }

    @Override
    public ApiResponse<Void> resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetPasswordToken(request.getToken())
            .orElseThrow(() -> new BadRequestException("Invalid reset token"));
        if (user.getResetPasswordExpiry().isBefore(LocalDateTime.now()))
            throw new BadRequestException("Reset token has expired");
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordExpiry(null);
        userRepository.save(user);
        return ApiResponse.success("Password reset successfully");
    }

    @Override
    public ApiResponse<Void> changePassword(ChangePasswordRequest request) {
        Long userId = securityUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword()))
            throw new BadRequestException("Current password is incorrect");
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ApiResponse.success("Password changed successfully");
    }

    @Override
    public UserResponse updateProfile(UpdateProfileRequest request) {
        Long userId = securityUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setFullName(request.getFullName());
        user.setPhone(request.getPhone());
        user = userRepository.save(user);

        providerRepository.findByUserId(userId).ifPresent(provider -> {
            if (request.getBusinessName() != null) provider.setBusinessName(request.getBusinessName());
            if (request.getBusinessDescription() != null) provider.setBusinessDescription(request.getBusinessDescription());
            if (request.getCity() != null) provider.setCity(request.getCity());
            if (request.getState() != null) provider.setState(request.getState());
            if (request.getPincode() != null) provider.setPincode(request.getPincode());
            providerRepository.save(provider);
        });

        customerRepository.findByUserId(userId).ifPresent(customer -> {
            if (request.getAddress() != null) customer.setAddress(request.getAddress());
            if (request.getCity() != null) customer.setCity(request.getCity());
            if (request.getState() != null) customer.setState(request.getState());
            if (request.getPincode() != null) customer.setPincode(request.getPincode());
            customerRepository.save(customer);
        });

        return toUserResponse(user);
    }

    @Override
    public UserResponse uploadProfilePicture(MultipartFile file) {
        Long userId = securityUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (user.getProfilePicture() != null) fileStorageUtil.deleteFile(user.getProfilePicture());
        String url = fileStorageUtil.storeFile(file, "users");
        user.setProfilePicture(url);
        return toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUserProfile() {
        Long userId = securityUtil.getCurrentUserId();
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return toUserResponse(user);
    }

    private AuthResponse buildAuthResponse(Authentication authentication, User user) {
        String accessToken = jwtTokenProvider.generateToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());
        return AuthResponse.builder()
            .accessToken(accessToken).refreshToken(refreshToken).tokenType("Bearer")
            .userId(user.getId()).fullName(user.getFullName())
            .email(user.getEmail()).roles(getRoleNames(user)).build();
    }

    private Set<String> getRoleNames(User user) {
        return user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toSet());
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
            .id(user.getId()).fullName(user.getFullName()).email(user.getEmail())
            .phone(user.getPhone()).profilePicture(user.getProfilePicture())
            .active(user.isActive()).roles(getRoleNames(user))
            .createdAt(user.getCreatedAt()).build();
    }
}
