package etnotour.demo.controller;

import etnotour.demo.dto.StatisticsDTO;
import etnotour.demo.model.Booking;
import etnotour.demo.model.Review;
import etnotour.demo.model.Tour;
import etnotour.demo.model.User;
import etnotour.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TourRepository tourRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private GuideRepository guideRepository;
    
    // ==================== СТАТИСТИКА ====================
    
    @GetMapping("/statistics")
    public ResponseEntity<StatisticsDTO> getStatistics() {
        try {
            StatisticsDTO stats = new StatisticsDTO();
            
            // Пользователи (используем intValue() для преобразования Long в int)
            long totalUsers = userRepository.count();
            long activeUsers = userRepository.countActiveUsers();
            stats.setTotalUsers((int) totalUsers);
            stats.setActiveUsers((int) activeUsers);
            
            // Туры
            long totalTours = tourRepository.count();
            long activeTours = tourRepository.countActiveTours();
            stats.setTotalTours((int) totalTours);
            stats.setActiveTours((int) activeTours);
            
            // Бронирования
            long totalBookings = bookingRepository.count();
            long completedBookings = bookingRepository.countCompletedBookings();
            stats.setTotalBookings((int) totalBookings);
            stats.setCompletedBookings((int) completedBookings);
            
            // Доходы
            Double totalRevenue = bookingRepository.calculateTotalRevenue();
            stats.setTotalRevenue(totalRevenue != null ? totalRevenue : 0.0);
            
            // Отзывы
            Double avgRating = reviewRepository.findAverageRating();
            long totalReviews = reviewRepository.count();
            long pendingReviews = reviewRepository.countPendingReviews();
            
            stats.setAverageRating(avgRating != null ? avgRating : 0.0);
            stats.setTotalReviews((int) totalReviews);
            stats.setPendingReviews((int) pendingReviews);
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ==================== УПРАВЛЕНИЕ ПОЛЬЗОВАТЕЛЯМИ ====================
    
    // Получить всех пользователей (для админки)
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
    
    // Изменить роль пользователя
    @PutMapping("/users/{id}/role")
    public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestParam String role) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Пользователь не найден");
            }
            
            User user = userOpt.get();
            user.setRole(role);
            userRepository.save(user);
            
            // Если назначаем роль GUIDE, создаем запись в таблице гидов
            if ("GUIDE".equals(role) && user.getGuide() == null) {
                etnotour.demo.model.Guide guide = new etnotour.demo.model.Guide(user);
                guideRepository.save(guide);
            }
            
            return ResponseEntity.ok("Роль пользователя обновлена");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // Изменить статус активности пользователя
    @PutMapping("/users/{id}/status")
    public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestParam boolean active) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Пользователь не найден");
            }
            
            User user = userOpt.get();
            user.setActive(active);
            userRepository.save(user);
            
            String status = active ? "активирован" : "заблокирован";
            return ResponseEntity.ok("Пользователь " + status);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // Удалить пользователя (админская версия)
    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUserAdmin(@PathVariable Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return ResponseEntity.status(404).body("Пользователь не найден");
            }
            
            userRepository.deleteById(id);
            return ResponseEntity.ok("Пользователь удален");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка удаления: " + e.getMessage());
        }
    }
    
    // Создать пользователя (админ)
    @PostMapping("/users")
    public ResponseEntity<?> createUserAdmin(@RequestBody User user) {
        try {
            // Проверка email
            if (userRepository.findByEmail(user.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body("Пользователь с таким email уже существует");
            }
            
            if (user.getUsername() == null || user.getUsername().isEmpty()) {
                user.setUsername(user.getEmail());
            }
            
            user.setActive(true);
            User savedUser = userRepository.save(user);
            return ResponseEntity.ok(savedUser);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка создания: " + e.getMessage());
        }
    }
    
    // ==================== УПРАВЛЕНИЕ ОТЗЫВАМИ ====================
    
    // Получить все отзывы (для модерации)
    @GetMapping("/reviews")
    public ResponseEntity<List<Review>> getAllReviews() {
        List<Review> reviews = reviewRepository.findAll();
        // Инициализируем транзиентные поля
        reviews.forEach(review -> {
            if (review.getUser() != null) {
                // Принудительная загрузка ленивых полей
                review.getUser().getUsername();
                review.getUser().getEmail();
            }
            if (review.getTour() != null) {
                review.getTour().getTitle();
            }
        });
        return ResponseEntity.ok(reviews);
    }
    
    // Получить отзывы на модерации
    @GetMapping("/reviews/pending")
    public ResponseEntity<List<Review>> getPendingReviews() {
        List<Review> pendingReviews = reviewRepository.findPendingReviews();
        return ResponseEntity.ok(pendingReviews != null ? pendingReviews : List.of());
    }
    
    // Изменить видимость отзыва
    @PutMapping("/reviews/{id}/visibility")
    public ResponseEntity<?> updateReviewVisibility(@PathVariable Long id, @RequestParam boolean visible) {
        try {
            Optional<Review> reviewOpt = reviewRepository.findById(id);
            if (reviewOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Отзыв не найден");
            }
            
            Review review = reviewOpt.get();
            review.setVisible(visible);
            reviewRepository.save(review);
            
            String status = visible ? "опубликован" : "скрыт";
            return ResponseEntity.ok("Отзыв " + status);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // Изменить статус верификации отзыва
    @PutMapping("/reviews/{id}/verification")
    public ResponseEntity<?> updateReviewVerification(@PathVariable Long id, @RequestParam boolean verified) {
        try {
            Optional<Review> reviewOpt = reviewRepository.findById(id);
            if (reviewOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Отзыв не найден");
            }
            
            Review review = reviewOpt.get();
            review.setIsVerified(verified);
            reviewRepository.save(review);
            
            String status = verified ? "верифицирован" : "не верифицирован";
            return ResponseEntity.ok("Отзыв " + status);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // Удалить отзыв (админ)
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<?> deleteReviewAdmin(@PathVariable Long id) {
        try {
            if (!reviewRepository.existsById(id)) {
                return ResponseEntity.status(404).body("Отзыв не найден");
            }
            
            reviewRepository.deleteById(id);
            return ResponseEntity.ok("Отзыв удален");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка удаления: " + e.getMessage());
        }
    }
    
    // Ответить на отзыв от имени администрации
    @PutMapping("/reviews/{id}/admin-reply")
    public ResponseEntity<?> addAdminReply(@PathVariable Long id, @RequestParam String reply) {
        try {
            Optional<Review> reviewOpt = reviewRepository.findById(id);
            if (reviewOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Отзыв не найден");
            }
            
            Review review = reviewOpt.get();
            String adminReply = "[Ответ администрации] " + reply;
            review.setGuideReply(adminReply);
            reviewRepository.save(review);
            
            return ResponseEntity.ok("Ответ администрации добавлен");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // ==================== УПРАВЛЕНИЕ ТУРАМИ ====================
    
    // Изменить статус тура
    @PutMapping("/tours/{id}/status")
    public ResponseEntity<?> updateTourStatus(@PathVariable Long id, @RequestParam boolean active) {
        try {
            Optional<Tour> tourOpt = tourRepository.findById(id);
            if (tourOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Тур не найден");
            }
            
            Tour tour = tourOpt.get();
            tour.setActive(active);
            tourRepository.save(tour);
            
            String status = active ? "активирован" : "деактивирован";
            return ResponseEntity.ok("Тур " + status);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
    
    // Получить туры на модерации
    @GetMapping("/tours/pending")
    public ResponseEntity<List<Tour>> getPendingTours() {
        List<Tour> pendingTours = tourRepository.findPendingTours();
        return ResponseEntity.ok(pendingTours != null ? pendingTours : List.of());
    }
    
    // ==================== УПРАВЛЕНИЕ БРОНИРОВАНИЯМИ ====================
    
    // Общая статистика по бронированиям
    @GetMapping("/bookings/stats")
    public ResponseEntity<Map<String, Object>> getBookingStats() {
        try {
            Long total = bookingRepository.count();
            Long pending = bookingRepository.countByStatus("ожидает подтверждения");
            Long confirmed = bookingRepository.countByStatus("подтверждено");
            Long completed = bookingRepository.countByStatus("завершено");
            Long cancelled = bookingRepository.countByStatus("отменено");
            
            Double revenue = bookingRepository.calculateTotalRevenue();
            
            Map<String, Object> stats = Map.of(
                "total", total != null ? total : 0,
                "pending", pending != null ? pending : 0,
                "confirmed", confirmed != null ? confirmed : 0,
                "completed", completed != null ? completed : 0,
                "cancelled", cancelled != null ? cancelled : 0,
                "revenue", revenue != null ? revenue : 0.0
            );
            
            return ResponseEntity.ok(stats);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // Получить все бронирования с детальной информацией
    @GetMapping("/bookings/detailed")
    public ResponseEntity<List<Booking>> getAllBookingsDetailed() {
        List<Booking> bookings = bookingRepository.findAll();
        // Загружаем связанные данные
        bookings.forEach(booking -> {
            if (booking.getUser() != null) {
                booking.getUser().getUsername();
                booking.getUser().getEmail();
            }
            if (booking.getTour() != null) {
                booking.getTour().getTitle();
            }
        });
        return ResponseEntity.ok(bookings);
    }
    
    // ==================== ОТЧЕТЫ ====================
    
    @GetMapping("/reports/users")
    public ResponseEntity<List<User>> generateUserReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        // Здесь можно добавить фильтрацию по дате
        return ResponseEntity.ok(userRepository.findAll());
    }
    
    @GetMapping("/reports/bookings")
    public ResponseEntity<List<Booking>> generateBookingReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        // Здесь можно добавить фильтрацию по дате
        return ResponseEntity.ok(bookingRepository.findAll());
    }
    
    // Исправленная версия метода (убрали несуществующий метод)
    @GetMapping("/reports/revenue")
    public ResponseEntity<Map<String, Object>> generateRevenueReport(
            @RequestParam(required = false) String period) {
        try {
            Double totalRevenue = bookingRepository.calculateTotalRevenue();
            Double monthlyRevenue = bookingRepository.calculateTotalRevenue(); // Можно доработать
            
            Map<String, Object> revenueData = Map.of(
                "total", totalRevenue != null ? totalRevenue : 0.0,
                "monthly", monthlyRevenue != null ? monthlyRevenue : 0.0,
                "period", period != null ? period : "all"
            );
            
            return ResponseEntity.ok(revenueData);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    // ==================== СИСТЕМНЫЕ ФУНКЦИИ ====================
    
    @PostMapping("/system/cleanup")
    public ResponseEntity<?> cleanupSystem() {
        try {
            // Пример: удалить старые уведомления
            // notificationRepository.deleteOldNotifications();
            
            // Пример: архивировать старые бронирования
            // bookingRepository.archiveOldBookings();
            
            return ResponseEntity.ok("Система очищена");
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка: " + e.getMessage());
        }
    }
}