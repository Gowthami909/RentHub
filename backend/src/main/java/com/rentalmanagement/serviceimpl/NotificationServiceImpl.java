package com.rentalmanagement.serviceimpl;

import com.rentalmanagement.constant.NotificationType;
import com.rentalmanagement.constant.RoleName;
import com.rentalmanagement.dto.response.NotificationResponse;
import com.rentalmanagement.dto.response.PageResponse;
import com.rentalmanagement.entity.Notification;
import com.rentalmanagement.entity.User;
import com.rentalmanagement.exception.ResourceNotFoundException;
import com.rentalmanagement.repository.NotificationRepository;
import com.rentalmanagement.repository.RoleRepository;
import com.rentalmanagement.repository.UserRepository;
import com.rentalmanagement.service.NotificationService;
import com.rentalmanagement.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SecurityUtil securityUtil;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository, RoleRepository roleRepository,
                                   SecurityUtil securityUtil) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.securityUtil = securityUtil;
    }

    @Override
    public void sendNotification(Long userId, String title, String message, NotificationType type) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        Notification notification = Notification.builder()
            .user(user).title(title).message(message).type(type).build();
        notificationRepository.save(notification);
    }

    @Override
    public void notifyAdmins(String title, String message) {
        roleRepository.findByName(RoleName.ROLE_ADMIN).ifPresent(adminRole ->
            userRepository.findAll().stream()
                .filter(u -> u.getRoles().contains(adminRole))
                .forEach(admin -> sendNotification(admin.getId(), title, message, NotificationType.GENERAL))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getMyNotifications(int page, int size) {
        Long userId = securityUtil.getCurrentUserId();
        Page<Notification> notifPage = notificationRepository
            .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size));
        List<NotificationResponse> content = notifPage.getContent().stream()
            .map(this::toResponse).toList();
        return PageResponse.<NotificationResponse>builder()
            .content(content).pageNo(page).pageSize(size)
            .totalElements(notifPage.getTotalElements())
            .totalPages(notifPage.getTotalPages())
            .last(notifPage.isLast()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository.countByUserIdAndReadFalse(securityUtil.getCurrentUserId());
    }

    @Override
    public void markAllAsRead() {
        notificationRepository.markAllAsReadByUserId(securityUtil.getCurrentUserId());
    }

    @Override
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new ResourceNotFoundException("Notification", "id", notificationId));
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
            .id(n.getId()).title(n.getTitle()).message(n.getMessage())
            .type(n.getType()).read(n.isRead()).referenceUrl(n.getReferenceUrl())
            .createdAt(n.getCreatedAt()).build();
    }
}
