
package com.sam.flipcart.dao;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.sam.flipcart.entities.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByTimestampDesc(int userId);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.userId = :userId AND n.unread = true")
    int countUnseenByUser(@Param("userId") int userId);

}

