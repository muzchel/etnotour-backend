package etnotour.demo.controller;

import etnotour.demo.dto.ReviewDTO;
import etnotour.demo.model.User;
import etnotour.demo.repository.UserRepository;
import etnotour.demo.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {
    
    private final ReviewService reviewService;
    private final UserRepository userRepository;
    
    public ReviewController(ReviewService reviewService, UserRepository userRepository) {
        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }
    
    // Получить отзывы по туру
    @GetMapping("/tour/{tourId}")
    public ResponseEntity<List<ReviewDTO>> getTourReviews(@PathVariable Long tourId) {
        List<ReviewDTO> reviews = reviewService.getReviewsByTourId(tourId);
        return ResponseEntity.ok(reviews);
    }
    
    // Получить отзывы пользователя
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewDTO>> getUserReviews(@PathVariable Long userId) {
        List<ReviewDTO> reviews = reviewService.getReviewsByUserId(userId);
        return ResponseEntity.ok(reviews);
    }
    
    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД: Создать отзыв
  @PostMapping
public ResponseEntity<?> createReview(
        @RequestParam("tourId") Long tourId,
        @RequestParam("rating") Integer rating,
        @RequestParam("comment") String comment,
        @RequestHeader(value = "Authorization", required = false) String authHeader) {
    try {
        System.out.println("=== СОЗДАНИЕ ОТЗЫВА (form-urlencoded) ===");
        System.out.println("tourId: " + tourId);
        System.out.println("rating: " + rating);
        System.out.println("comment: " + comment);
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Не авторизован. Нет токена.");
        }
        
        // Извлекаем токен
        String token = authHeader.substring(7);
        String decoded = new String(java.util.Base64.getDecoder().decode(token));
        String[] parts = decoded.split(":");
        
        if (parts.length < 1) {
            return ResponseEntity.status(401).body("Неверный формат токена");
        }
        
        Long userId;
        try {
            userId = Long.parseLong(parts[0]);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(401).body("Неверный ID пользователя в токене");
        }
        
        // Находим пользователя
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        
        // Создаем ReviewDTO
        ReviewDTO reviewDTO = new ReviewDTO();
        reviewDTO.setTourId(tourId);
        reviewDTO.setRating(rating);
        reviewDTO.setComment(comment);
        
        // Проверка, что пользователь уже оставлял отзыв на этот тур
        if (reviewService.hasUserReviewedTour(currentUser.getId(), tourId)) {
            return ResponseEntity.status(409).body("Вы уже оставляли отзыв на этот тур");
        }
        
        ReviewDTO createdReview = reviewService.createReview(reviewDTO, currentUser);
        return ResponseEntity.ok(createdReview);
        
    } catch (Exception e) {
        System.err.println("❌ ОШИБКА создания отзыва: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.status(500).body("Ошибка создания отзыва: " + e.getMessage());
    }
}
    
    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД: Добавить ответ гида
    @PutMapping("/{id}/reply")
    public ResponseEntity<?> addGuideReply(
            @PathVariable Long id,
            @RequestBody String reply,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Не авторизован");
            }
            
            // Извлекаем userId из токена
            String token = authHeader.substring(7);
            String decoded = new String(java.util.Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");
            
            if (parts.length < 1) {
                return ResponseEntity.status(401).body("Неверный токен");
            }
            
            Long userId = Long.parseLong(parts[0]);
            User currentUser = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            // Проверка, что текущий пользователь - гид этого тура
            ReviewDTO updatedReview = reviewService.addGuideReply(id, reply, currentUser);
            return ResponseEntity.ok(updatedReview);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }
    
    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД: Удалить отзыв
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReview(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Не авторизован");
            }
            
            // Извлекаем userId из токена
            String token = authHeader.substring(7);
            String decoded = new String(java.util.Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");
            
            if (parts.length < 1) {
                return ResponseEntity.status(401).body("Неверный токен");
            }
            
            Long userId = Long.parseLong(parts[0]);
            User currentUser = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            
            reviewService.deleteReview(id, currentUser);
            return ResponseEntity.ok("Отзыв удален");
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }
    
    // Получить средний рейтинг тура
    @GetMapping("/tour/{tourId}/average")
    public ResponseEntity<Double> getTourAverageRating(@PathVariable Long tourId) {
        Double average = reviewService.getAverageRatingByTourId(tourId);
        return ResponseEntity.ok(average);
    }
    
    // 🔥 ИСПРАВЛЕННЫЙ МЕТОД: Проверить, оставлял ли пользователь отзыв
    @GetMapping("/check/{tourId}")
    public ResponseEntity<?> checkUserReview(
            @PathVariable Long tourId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Не авторизован");
            }
            
            // Извлекаем userId из токена
            String token = authHeader.substring(7);
            String decoded = new String(java.util.Base64.getDecoder().decode(token));
            String[] parts = decoded.split(":");
            
            if (parts.length < 1) {
                return ResponseEntity.status(401).body("Неверный токен");
            }
            
            Long userId = Long.parseLong(parts[0]);
            
            boolean hasReviewed = reviewService.hasUserReviewedTour(userId, tourId);
            return ResponseEntity.ok(hasReviewed);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }
}