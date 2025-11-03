package com.foodpe.backend.notification.repository;

import com.foodpe.backend.notification.model.NotificationEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for NotificationEntity handling database operations.
 */
@Repository
public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    
    // Find notifications by user, ordered by creation date descending
    Page<NotificationEntity> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    // Find unread notifications
    Page<NotificationEntity> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    // Count unread notifications
    Long countByUserIdAndIsReadFalse(Long userId);
    
    // Find recent notifications (used by getNotificationStats)
    @Query("SELECT n FROM NotificationEntity n WHERE n.user.id = :userId " +
           "AND n.createdAt >= :fromDate " +
           "ORDER BY n.createdAt DESC")
    List<NotificationEntity> findRecentNotifications(
        @Param("userId") Long userId, 
        @Param("fromDate") LocalDateTime fromDate
    );
    
    // Mark all as read using a single bulk update query
    @Modifying
    @Query("UPDATE NotificationEntity n SET n.isRead = true WHERE n.user.id = :userId AND n.isRead = false")
    void markAllAsReadByUserId(@Param("userId") Long userId);
    
    // Delete old notifications (older than the specified date)
    @Modifying
    void deleteByCreatedAtBefore(LocalDateTime date);
}
