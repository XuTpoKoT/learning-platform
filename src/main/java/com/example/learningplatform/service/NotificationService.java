package com.example.learningplatform.service;

import com.example.learningplatform.domain.Notification;
import com.example.learningplatform.domain.User;
import com.example.learningplatform.domain.enums.NotificationType;
import com.example.learningplatform.api.model.NotificationCreateRequest;
import com.example.learningplatform.api.model.NotificationResponse;
import com.example.learningplatform.exception.NotFoundException;
import com.example.learningplatform.mapper.DtoMapper;
import com.example.learningplatform.repository.NotificationRepository;
import com.example.learningplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final DtoMapper mapper;

    @Transactional
    public NotificationResponse create(NotificationCreateRequest request) {
        User recipient = userRepository.findById(request.recipientId())
                .orElseThrow(() -> new NotFoundException("User with id " + request.recipientId() + " not found"));
        return mapper.toNotificationResponse(create(recipient, request.title(), request.message(), request.type()));
    }

    @Transactional
    public void notify(User recipient, String title, String message, NotificationType type) {
        create(recipient, title, message, type);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> findByRecipient(Long recipientId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId).stream()
                .map(mapper::toNotificationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long countUnread(Long recipientId) {
        return notificationRepository.countByRecipientIdAndReadFalse(recipientId);
    }

    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification notification = getNotification(id);
        notification.setRead(true);
        return mapper.toNotificationResponse(notification);
    }

    @Transactional
    public void markAllRead(Long recipientId) {
        List<Notification> notifications = notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        notifications.forEach(notification -> notification.setRead(true));
    }

    @Transactional
    public void delete(Long id) {
        notificationRepository.delete(getNotification(id));
    }

    private Notification create(User recipient, String title, String message, NotificationType type) {
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);
        return notificationRepository.save(notification);
    }

    private Notification getNotification(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification with id " + id + " not found"));
    }
}
