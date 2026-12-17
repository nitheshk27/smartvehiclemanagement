package com.vehicle.service;

import com.vehicle.dto.NotificationResponse;
import com.vehicle.exception.ResourceNotFoundException;
import com.vehicle.exception.UnauthorizedAccessException;
import com.vehicle.model.Notification;
import com.vehicle.model.Role;
import com.vehicle.model.User;
import com.vehicle.model.VehicleUtils;
import com.vehicle.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(User currentUser) {
        List<Notification> list = (currentUser.getRole() == Role.ADMIN)
                ? notificationRepository.findAllOrdered()
                : notificationRepository.findByUserIdOrdered(currentUser.getId());
        return list.stream().map(this::mapToResponse).toList();
    }

    public NotificationResponse markAsRead(User currentUser, Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with ID: " + id));
        if (currentUser.getRole() != Role.ADMIN) {
            if (notification.getUser() == null || !currentUser.getId().equals(notification.getUser().getId())) {
                throw new UnauthorizedAccessException("Cannot modify another user's notification.");
            }
        }
        notification.setRead(true);
        return mapToResponse(notificationRepository.save(notification));
    }

    public void markAllAsRead(User currentUser) {
        List<Notification> list = (currentUser.getRole() == Role.ADMIN)
                ? notificationRepository.findAllOrdered()
                : notificationRepository.findByUserIdOrdered(currentUser.getId());
        list.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(list);
    }

    private NotificationResponse mapToResponse(Notification n) {
        NotificationResponse res = new NotificationResponse();
        res.setId(n.getId());
        res.setUserId(n.getUser() != null ? n.getUser().getId() : null);
        if (n.getVehicle() != null) {
            res.setVehicleId(n.getVehicle().getId());
            res.setRegistrationNumber(VehicleUtils.formatRegistrationNumber(n.getVehicle().getRegistrationNumber()));
        }
        res.setTitle(n.getTitle());
        res.setMessage(n.getMessage());
        res.setType(n.getType().name());
        res.setRead(n.isRead());
        res.setCreatedAt(n.getCreatedAt());
        return res;
    }
}
