package com.sam.flipcart.services;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sam.flipcart.dao.NotificationRepository;
import com.sam.flipcart.entities.Notification;

@Service
public class NotificationService {
	

    @Autowired
    private NotificationRepository notificationRepository;

   

    public List<Notification> getUserNotifications(int userId) {
        return notificationRepository.findByUserIdOrderByTimestampDesc(userId);
    }

    public void markAsRead(Long id) {
        Notification n = notificationRepository.findById(id).orElse(null);
        if (n != null) {
            n.setUnread(false);
            notificationRepository.save(n);
        }
    }

    public int getUnseenNotificationCount(int userId) {
        return notificationRepository.countUnseenByUser(userId);
    }

}
