package etnotour.demo.repository;

import etnotour.demo.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Найти уведомления получателя
    List<Notification> findByReceiverId(Long receiverId);
    
    // Найти непрочитанные уведомления
    List<Notification> findByReceiverIdAndIsReadFalse(Long receiverId);
    
    // Найти уведомления связанные с туром
    List<Notification> findByRelatedTourId(Long tourId);
    
    // Подсчитать непрочитанные
    long countByReceiverIdAndIsReadFalse(Long receiverId);
    
    // Получить участников тура (нужно для отправки уведомлений)
    @Query("SELECT DISTINCT b.user.id FROM Booking b WHERE b.tour.id = :tourId")
    List<Long> findUserIdsByTourId(@Param("tourId") Long tourId);
}