package etnotour.demo.controller;

import etnotour.demo.model.Notification;
import etnotour.demo.model.User;
import etnotour.demo.repository.BookingRepository;
import etnotour.demo.repository.NotificationRepository;
import etnotour.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // 🔥 СОЗДАТЬ УВЕДОМЛЕНИЕ
    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody Notification notification) {
        try {
            Notification saved = notificationRepository.save(notification);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // 🔥 ОТПРАВИТЬ ВСЕМ УЧАСТНИКАМ ТУРА
    @PostMapping("/tour/{tourId}")
    public ResponseEntity<String> sendToTourParticipants(
            @PathVariable Long tourId,
            @RequestParam String message,
            @RequestParam String type) {
        
        try {
            // 1. Находим ID участников тура
            List<Long> userIds = notificationRepository.findUserIdsByTourId(tourId);
            
            if (userIds.isEmpty()) {
                return ResponseEntity.ok("У тура нет участников");
            }
            
            // 2. Создаем уведомления для каждого участника
            for (Long userId : userIds) {
                User receiver = userRepository.findById(userId).orElse(null);
                if (receiver != null) {
                    Notification notification = new Notification();
                    notification.setTitle("Сообщение от гида");
                    notification.setMessage(message);
                    notification.setType(type);
                    notification.setRelatedTourId(tourId);
                    notification.setReceiver(receiver);
                    notificationRepository.save(notification);
                }
            }
            
            return ResponseEntity.ok("Уведомления отправлены " + userIds.size() + " участникам");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // 🔥 ПОЛУЧИТЬ УВЕДОМЛЕНИЯ ПОЛЬЗОВАТЕЛЯ
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        try {
            List<Notification> notifications = notificationRepository.findByReceiverId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // 🔥 ПОЛУЧИТЬ КОЛИЧЕСТВО НЕПРОЧИТАННЫХ
    @GetMapping("/user/{userId}/unread/count")
    public ResponseEntity<Long> getUnreadCount(@PathVariable Long userId) {
        try {
            long count = notificationRepository.countByReceiverIdAndIsReadFalse(userId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            return ResponseEntity.ok(0L);
        }
    }
    
    // 🔥 ПОЛУЧИТЬ НЕПРОЧИТАННЫЕ УВЕДОМЛЕНИЯ
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(@PathVariable Long userId) {
        try {
            List<Notification> notifications = notificationRepository.findByReceiverIdAndIsReadFalse(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    // 🔥 ПОМЕТИТЬ КАК ПРОЧИТАННОЕ
    @PutMapping("/{id}/read")
    public ResponseEntity<String> markAsRead(@PathVariable Long id) {
        try {
            Notification notification = notificationRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Уведомление не найдено"));
            
            notification.setRead(true);
            notificationRepository.save(notification);
            
            return ResponseEntity.ok("Уведомление помечено как прочитанное");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // 🔥 УДАЛИТЬ УВЕДОМЛЕНИЕ
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteNotification(@PathVariable Long id) {
        try {
            if (notificationRepository.existsById(id)) {
                notificationRepository.deleteById(id);
                return ResponseEntity.ok("Уведомление удалено");
            }
            return ResponseEntity.badRequest().body("Уведомление не найдено");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // 🔥 ПОЛУЧИТЬ ВСЕХ УЧАСТНИКОВ ТУРА
    @GetMapping("/tour/{tourId}/participants")
    public ResponseEntity<List<User>> getTourParticipants(@PathVariable Long tourId) {
        try {
            List<Long> userIds = notificationRepository.findUserIdsByTourId(tourId);
            List<User> participants = userRepository.findAllById(userIds);
            return ResponseEntity.ok(participants);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}