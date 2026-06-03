package com.sakib.crm.repository;

import com.sakib.crm.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipient_UsernameOrderByCreatedAtDesc(String username);

    List<Notification> findByRecipient_UsernameAndReadFalseOrderByCreatedAtDesc(String username);

    long countByRecipient_UsernameAndReadFalse(String username);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.read = true WHERE n.recipient.username = :username")
    void markAllAsRead(String username);


    void deleteByRecipientUsername(String username);
    List<Notification> findTop5ByOrderByCreatedAtDesc();

}