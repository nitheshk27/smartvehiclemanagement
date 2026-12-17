package com.vehicle.repository;

import com.vehicle.model.Notification;
import com.vehicle.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT n FROM Notification n LEFT JOIN FETCH n.vehicle ORDER BY n.createdAt DESC")
    List<Notification> findAllOrdered();

    @Query("SELECT n FROM Notification n LEFT JOIN FETCH n.vehicle WHERE n.user.id = :userId ORDER BY n.createdAt DESC")
    List<Notification> findByUserIdOrdered(@Param("userId") Long userId);

    long countByUserIdAndIsReadFalse(Long userId);

    long countByIsReadFalse();

    boolean existsByVehicleIdAndTypeAndTitle(Long vehicleId, NotificationType type, String title);
}
