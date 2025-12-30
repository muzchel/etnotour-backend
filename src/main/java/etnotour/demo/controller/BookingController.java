package etnotour.demo.controller;

import etnotour.demo.model.Booking;
import etnotour.demo.model.Tour;
import etnotour.demo.model.User;
import etnotour.demo.repository.BookingRepository;
import etnotour.demo.repository.TourRepository;
import etnotour.demo.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final TourRepository tourRepository;

    public BookingController(BookingRepository bookingRepository,
                             UserRepository userRepository,
                             TourRepository tourRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.tourRepository = tourRepository;
    }

    // Внутренний класс для запроса
    public static class BookingRequest {
        private Long tourId;
        private Long userId;
        private String status;
        private String note;
        
        // Геттеры и сеттеры
        public Long getTourId() { return tourId; }
        public void setTourId(Long tourId) { this.tourId = tourId; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
    }
    
    // Внутренний класс для ответа
    public static class BookingResponse {
        private Long id;
        private LocalDate bookedAt;
        private String status;
        private String note;
        private Long tourId;
        private Long userId;
        private String tourTitle;
        
        // 🔥 ДОБАВЛЕНО: данные пользователя
        private String userName;
        private String userEmail;
        private String userPhone;
        
        // Геттеры и сеттеры
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public LocalDate getBookedAt() { return bookedAt; }
        public void setBookedAt(LocalDate bookedAt) { this.bookedAt = bookedAt; }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public String getNote() { return note; }
        public void setNote(String note) { this.note = note; }
        
        public Long getTourId() { return tourId; }
        public void setTourId(Long tourId) { this.tourId = tourId; }
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public String getTourTitle() { return tourTitle; }
        public void setTourTitle(String tourTitle) { this.tourTitle = tourTitle; }
        
        // 🔥 ДОБАВЛЕНО: геттеры и сеттеры пользователя
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
        
        public String getUserEmail() { return userEmail; }
        public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
        
        public String getUserPhone() { return userPhone; }
        public void setUserPhone(String userPhone) { this.userPhone = userPhone; }
    }

    // ✅ Получить все бронирования (для админа)
    @GetMapping
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    // ✅ Создать новое бронирование
    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        try {
            Long tourId = booking.getTourId();
            Long userId = booking.getUserId();
            
            if (tourId == null) {
                return ResponseEntity.badRequest().body("tourId обязателен");
            }
            if (userId == null) {
                return ResponseEntity.badRequest().body("userId обязателен");
            }
            
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            Tour tour = tourRepository.findById(tourId)
                    .orElseThrow(() -> new RuntimeException("Тур не найден"));

            Booking newBooking = new Booking();
            newBooking.setUser(user);
            newBooking.setTour(tour);
            newBooking.setBookedAt(LocalDate.now());
            newBooking.setStatus(booking.getStatus() != null ? booking.getStatus() : "ожидает подтверждения");
            newBooking.setNote(booking.getNote());

            Booking saved = bookingRepository.save(newBooking);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Ошибка при бронировании: " + e.getMessage());
        }
    }

    // ✅ Получить бронирования конкретного пользователя
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsByUser(@PathVariable Long userId) {
        try {
            List<Booking> bookings = bookingRepository.findByUserId(userId);
            
            if (bookings.isEmpty()) {
                return ResponseEntity.ok(List.of());
            }
            
            // Загружаем полные данные о турах
            bookings.forEach(booking -> {
                if (booking.getTour() != null && booking.getTour().getId() != null) {
                    Tour fullTour = tourRepository.findById(booking.getTour().getId())
                        .orElse(null);
                    booking.setTour(fullTour);
                    
                    if (fullTour != null && fullTour.getGuide() != null) {
                        fullTour.setReviews(null);
                    }
                }
            });
            
            List<BookingResponse> response = bookings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }

    // ✅ Обновить статус бронирования
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long id, @RequestParam String status) {
        Optional<Booking> bookingOpt = bookingRepository.findById(id);
        
        if (bookingOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Бронирование не найдено");
        }
        
        Booking booking = bookingOpt.get();
        booking.setStatus(status);
        bookingRepository.save(booking);
        
        BookingResponse response = convertToResponse(booking);
        return ResponseEntity.ok(response);
    }

    // ✅ Удалить бронирование
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        if (!bookingRepository.existsById(id)) {
            return ResponseEntity.status(404).body("Бронирование не найдено");
        }
        bookingRepository.deleteById(id);
        return ResponseEntity.ok("Бронирование удалено");
    }
    
    // ✅ Получить бронирования для туров гида
    @GetMapping("/guide/tours/{tourId}")
    public ResponseEntity<?> getBookingsForGuideTour(
            @PathVariable Long tourId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            // Проверяем авторизацию
            User user = getUserFromAuthHeader(authHeader);
            if (user == null) {
                return ResponseEntity.status(401).body("Не авторизован");
            }
            
            // Проверяем что пользователь - гид
            if (!"GUIDE".equals(user.getRole())) {
                return ResponseEntity.status(403).body("Только гиды могут просматривать участников");
            }
            
            // Проверяем что тур принадлежит этому гиду
            Optional<Tour> tourOpt = tourRepository.findById(tourId);
            if (tourOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Тур не найден");
            }
            
            Tour tour = tourOpt.get();
            if (tour.getGuide() == null || !tour.getGuide().getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body("Это не ваш тур");
            }
            
            // Получаем бронирования для этого тура
            List<Booking> bookings = bookingRepository.findAll().stream()
                    .filter(b -> b.getTour() != null && b.getTour().getId().equals(tourId))
                    .collect(Collectors.toList());
            
            // 🔥 ЗАГРУЖАЕМ ПОЛНЫЕ ДАННЫЕ ПОЛЬЗОВАТЕЛЕЙ
            bookings.forEach(booking -> {
                if (booking.getUser() != null && booking.getUser().getId() != null) {
                    User fullUser = userRepository.findById(booking.getUser().getId())
                        .orElse(null);
                    booking.setUser(fullUser);
                }
                
                if (booking.getTour() != null && booking.getTour().getId() != null) {
                    Tour fullTour = tourRepository.findById(booking.getTour().getId())
                        .orElse(null);
                    booking.setTour(fullTour);
                }
            });
            
            // 🔥 Возвращаем BookingResponse с данными пользователя
            List<BookingResponse> response = bookings.stream()
                    .map(this::convertToResponse)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }

    // ✅ Изменить статус бронирования (гид)
    @PutMapping("/guide/{id}/status")
    public ResponseEntity<?> updateBookingStatusByGuide(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            User user = getUserFromAuthHeader(authHeader);
            if (user == null || !"GUIDE".equals(user.getRole())) {
                return ResponseEntity.status(403).body("Только гиды могут изменять статусы");
            }
            
            Optional<Booking> bookingOpt = bookingRepository.findById(id);
            if (bookingOpt.isEmpty()) {
                return ResponseEntity.status(404).body("Бронирование не найдено");
            }
            
            Booking booking = bookingOpt.get();
            
            // Проверяем что тур принадлежит этому гиду
            if (booking.getTour() == null || booking.getTour().getGuide() == null || 
                !booking.getTour().getGuide().getUser().getId().equals(user.getId())) {
                return ResponseEntity.status(403).body("Это не ваш тур");
            }
            
            booking.setStatus(status);
            Booking saved = bookingRepository.save(booking);
            
            BookingResponse response = convertToResponse(saved);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }

    // 🔥 Вспомогательный метод для преобразования Booking в BookingResponse
    private BookingResponse convertToResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setBookedAt(booking.getBookedAt());
        response.setStatus(booking.getStatus());
        response.setNote(booking.getNote());
        
        if (booking.getUser() != null) {
            response.setUserId(booking.getUser().getId());
            response.setUserName(booking.getUser().getFullName());      // имя
            response.setUserEmail(booking.getUser().getEmail());        // почта
            response.setUserPhone(booking.getUser().getPhone());        // телефон
        }
        
        if (booking.getTour() != null) {
            response.setTourId(booking.getTour().getId());
            response.setTourTitle(booking.getTour().getTitle());
        }
        
        return response;
    }

    // 🔥 Метод для получения пользователя из токена
    private User getUserFromAuthHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                String decoded = new String(java.util.Base64.getDecoder().decode(token));
                String[] parts = decoded.split(":");
                
                if (parts.length >= 1) {
                    Long userId = Long.parseLong(parts[0]);
                    return userRepository.findById(userId).orElse(null);
                }
            } catch (Exception e) {
                System.err.println("Ошибка декодирования токена: " + e.getMessage());
            }
        }
        return null;
    }
}