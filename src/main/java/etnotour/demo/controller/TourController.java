package etnotour.demo.controller;

import etnotour.demo.dto.TourRouteDTO;
import etnotour.demo.model.*;
import etnotour.demo.repository.*;
import etnotour.demo.service.TourRouteService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api/tours")
@CrossOrigin(origins = "*")
public class TourController {

    private final TourRepository tourRepository;
    private final UserRepository userRepository;
    private final GuideRepository guideRepository;
      private final ReviewRepository reviewRepository; // 🔥 ДОБАВЬ ЭТУ СТРОКУ

    public TourController(TourRepository tourRepository, 
                         UserRepository userRepository,
                         GuideRepository guideRepository,
                         ReviewRepository reviewRepository) {
        this.tourRepository = tourRepository;
        this.userRepository = userRepository;
        this.guideRepository = guideRepository;
        this.reviewRepository = reviewRepository;
    }

    @Autowired
    private TourRouteService routeService;

  @PostMapping("/{tourId}/route")
public ResponseEntity<TourRouteDTO> saveRoute(@PathVariable Long tourId, @RequestBody TourRouteDTO dto) {
    TourRoute route = routeService.fromDTO(tourId, dto);
    TourRoute saved = routeService.saveRoute(tourId, route);
    return ResponseEntity.ok(routeService.toDTO(saved));
}

@GetMapping("/{tourId}/route")
public ResponseEntity<TourRouteDTO> getRoute(@PathVariable Long tourId) {
    return routeService.getRoute(tourId)
            .map(route -> ResponseEntity.ok(routeService.toDTO(route)))
            .orElse(ResponseEntity.notFound().build());
}
@PutMapping("/{tourId}/route")
public ResponseEntity<TourRoute> updateRoute(@PathVariable Long tourId, @RequestBody TourRoute route) {
    return ResponseEntity.ok(routeService.updateRoute(tourId, route));
}

    @DeleteMapping("/{tourId}/route")
    public ResponseEntity<Void> deleteRoute(@PathVariable Long tourId) {
        routeService.deleteRoute(tourId);
        return ResponseEntity.ok().build();
    }


    // ============================
    // 3️⃣ Создать тур (С ЛОГИРОВАНИЕМ)
    // ============================
  @PostMapping
public ResponseEntity<?> createTour(@RequestBody Tour tour,
                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
    try {
        System.out.println("=== СОЗДАНИЕ ТУРА ===");
        System.out.println("Auth Header: " + authHeader);
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Не авторизован. Нет токена.");
        }
        
        // 🔥 Извлекаем токен (Base64: user_id:timestamp)
        String token = authHeader.substring(7);
        System.out.println("Токен: " + token);
        
        // Декодируем Base64
        String decoded;
        try {
            decoded = new String(java.util.Base64.getDecoder().decode(token));
            System.out.println("Декодированный токен: " + decoded);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Неверный формат токена");
        }
        
        // Токен должен быть в формате "user_id:timestamp"
        String[] parts = decoded.split(":");
        if (parts.length < 1) {
            return ResponseEntity.status(401).body("Неверный формат токена");
        }
        
        Long userId;
        try {
            userId = Long.parseLong(parts[0]);
            System.out.println("User ID из токена: " + userId);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(401).body("Неверный ID пользователя в токене");
        }
        
        // Находим пользователя
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Пользователь не найден");
        }
        
        User user = userOpt.get();
        System.out.println("Пользователь: ID=" + user.getId() + 
                         ", Email=" + user.getEmail() + 
                         ", Role=" + user.getRole());
        
        if (!"GUIDE".equals(user.getRole())) {
            return ResponseEntity.status(403).body("Только гиды могут создавать туры");
        }
        
        // 🔥 Ищем гида по USER_ID
        Optional<Guide> guideOpt = guideRepository.findByUserId(user.getId());
        System.out.println("Гид найден по userId " + user.getId() + ": " + guideOpt.isPresent());
        
        if (guideOpt.isEmpty()) {
            System.out.println("❌ Гид не найден в таблице guides для user_id=" + user.getId());
            
            // Показываем всех гидов для отладки
            List<Guide> allGuides = guideRepository.findAll();
            System.out.println("Все гиды в БД:");
            for (Guide g : allGuides) {
                System.out.println("  - Гид ID=" + g.getId() + 
                                 ", User ID=" + (g.getUser() != null ? g.getUser().getId() : "null"));
            }
            
            return ResponseEntity.status(404)
                .body("Гид не найден. Создайте запись гида для пользователя " + user.getId());
        }
        
        Guide guide = guideOpt.get();
        System.out.println("✅ Найден гид: ID=" + guide.getId());
        
        // Устанавливаем гида для тура
        tour.setGuide(guide);
        System.out.println("✅ Гид установлен для тура!");
        
        // Сохраняем тур
        Tour saved = tourRepository.save(tour);
        System.out.println("💾 Тур сохранен с ID: " + saved.getId());
        System.out.println("Guide в сохраненном туре: " + 
                         (saved.getGuide() != null ? saved.getGuide().getId() : "NULL"));
        
        return ResponseEntity.ok(saved);
        
    } catch (Exception e) {
        System.err.println("❌ ОШИБКА создания тура: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.status(500).body("Ошибка создания тура: " + e.getMessage());
    }
}

    // ============================
    // 10️⃣ ДЕБАГ: Проверить туры гида
    // ============================
    @GetMapping("/debug/guide/{guideId}")
    public ResponseEntity<?> debugGuideTours(@PathVariable Long guideId) {
        try {
            System.out.println("=== ДЕБАГ: Проверка туров гида " + guideId + " ===");
            
            // 1. Проверяем есть ли гид
            Optional<Guide> guideOpt = guideRepository.findById(guideId);
            if (guideOpt.isEmpty()) {
                System.out.println("❌ Гид не найден");
                return ResponseEntity.status(404).body("Гид не найден");
            }
            
            Guide guide = guideOpt.get();
            System.out.println("✅ Гид найден: ID=" + guide.getId() + 
                             ", User ID=" + guide.getUser().getId() + 
                             ", Email=" + guide.getUser().getEmail());
            
            // 2. Проверяем метод репозитория
            List<Tour> tours = tourRepository.findByGuide(guide);
            System.out.println("Метод findByGuide вернул: " + tours.size() + " туров");
            
            // 3. Проверяем все туры
            List<Tour> allTours = tourRepository.findAll();
            System.out.println("Всего туров в БД: " + allTours.size());
            
            int countWithGuide = 0;
            for (Tour t : allTours) {
                System.out.println("Тур ID=" + t.getId() + 
                                 ", Название='" + t.getTitle() + "'" +
                                 ", Guide=" + (t.getGuide() != null ? t.getGuide().getId() : "NULL"));
                if (t.getGuide() != null && t.getGuide().getId().equals(guideId)) {
                    countWithGuide++;
                }
            }
            
            System.out.println("Туров с этим гидом: " + countWithGuide);
            
            Map<String, Object> response = new HashMap<>();
            response.put("guide_id", guide.getId());
            response.put("guide_email", guide.getUser().getEmail());
            response.put("tours_count", tours.size());
            response.put("all_tours_count", allTours.size());
            response.put("tours_with_this_guide", countWithGuide);
            response.put("tours", tours);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }

    // ============================
    // 11️⃣ ДЕБАГ: Все туры
    // ============================
    @GetMapping("/debug/all")
    public ResponseEntity<?> debugAllTours() {
        try {
            System.out.println("=== ДЕБАГ: Все туры ===");
            
            List<Tour> tours = tourRepository.findAll();
            List<Map<String, Object>> result = new ArrayList<>();
            
            for (Tour tour : tours) {
                Map<String, Object> tourData = new HashMap<>();
                tourData.put("id", tour.getId());
                tourData.put("title", tour.getTitle());
                tourData.put("guide_id", tour.getGuide() != null ? tour.getGuide().getId() : null);
                tourData.put("guide_email", tour.getGuide() != null && tour.getGuide().getUser() != null ? 
                            tour.getGuide().getUser().getEmail() : null);
                result.add(tourData);
                
                System.out.println("Тур ID=" + tour.getId() + 
                                 " '" + tour.getTitle() + "'" +
                                 ", Guide ID=" + (tour.getGuide() != null ? tour.getGuide().getId() : "NULL"));
            }
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
        }
    }

    // ============================
    // 8️⃣ Получить туры гида
    // ============================
   @GetMapping("/guide/{guideId}")
public ResponseEntity<?> getToursByGuide(@PathVariable Long guideId) {
    try {
        Optional<Guide> guideOpt = guideRepository.findById(guideId);
        if (guideOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Гид не найден");
        }
        
        List<Tour> tours = tourRepository.findByGuide(guideOpt.get());
        List<Map<String, Object>> responseList = new ArrayList<>();
        
        for (Tour tour : tours) {
            Map<String, Object> tourData = new HashMap<>();
            tourData.put("id", tour.getId());
            tourData.put("title", tour.getTitle());
            tourData.put("price", tour.getPrice());
            tourData.put("startDate", tour.getStartDate());
            tourData.put("endDate", tour.getEndDate());
            
            // 🔥 РЕЙТИНГ
            Double averageRating = 0.0;
            Long reviewCount = 0L;
            
            if (reviewRepository != null) {
                Double avg = reviewRepository.findAverageRatingByTourId(tour.getId());
                if (avg != null) averageRating = Math.round(avg * 10.0) / 10.0;
                
                Long count = reviewRepository.countByTourId(tour.getId());
                if (count != null) reviewCount = count;
            }
            
            tourData.put("averageRating", averageRating);
            tourData.put("reviewCount", reviewCount);
            
            responseList.add(tourData);
        }
        
        return ResponseEntity.ok(responseList);
        
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
    }
}

    // ============================
    // 9️⃣ Получить туры текущего гида
    // ============================
 @GetMapping("/my-tours")
public ResponseEntity<?> getMyTours(@RequestHeader(value = "Authorization", required = false) String authHeader) {
    try {
        System.out.println("=== ПОЛУЧЕНИЕ ТУРОВ ГИДА ===");
        System.out.println("Auth Header: " + authHeader);
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Не авторизован");
        }
        
        // Извлекаем токен
        String token = authHeader.substring(7);
        String decoded = new String(java.util.Base64.getDecoder().decode(token));
        String[] parts = decoded.split(":");
        
        if (parts.length < 1) {
            return ResponseEntity.status(401).body("Неверный токен");
        }
        
        Long userId = Long.parseLong(parts[0]);
        Optional<User> userOpt = userRepository.findById(userId);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Пользователь не найден");
        }
        
        User user = userOpt.get();
        if (!"GUIDE".equals(user.getRole())) {
            return ResponseEntity.status(403).body("Только для гидов");
        }
        
        Optional<Guide> guideOpt = guideRepository.findByUserId(user.getId());
        if (guideOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Гид не найден");
        }
        
        List<Tour> tours = tourRepository.findByGuide(guideOpt.get());
        System.out.println("Найдено туров: " + tours.size());
        return ResponseEntity.ok(tours);
        
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
    }
}
    // Остальные методы без изменений...
    // getAllTours, getTour, updateTour, deleteTour, uploadImage, getImage, deleteAllPhotos
    
    // ============================
    // 1️⃣ Получить все туры
    // ============================
   // ============================
// 1️⃣ Получить все туры с рейтингом
// ============================
@GetMapping
public ResponseEntity<List<Map<String, Object>>> getAllTours() {
    try {
        List<Tour> tours = tourRepository.findAll();
        List<Map<String, Object>> responseList = new ArrayList<>();
        
        for (Tour tour : tours) {
            Map<String, Object> tourData = new HashMap<>();
            tourData.put("id", tour.getId());
            tourData.put("title", tour.getTitle());
            tourData.put("description", tour.getDescription());
            tourData.put("price", tour.getPrice());
            tourData.put("startDate", tour.getStartDate());
            tourData.put("endDate", tour.getEndDate());
            tourData.put("destination", tour.getDestination());
            tourData.put("guide", tour.getGuide());
            tourData.put("imageUrls", tour.getImageUrls());
            
            // 🔥 ВЫЧИСЛЯЕМ РЕЙТИНГ ДЛЯ КАЖДОГО ТУРА
            Double averageRating = 0.0;
            Long reviewCount = 0L;
            
            if (reviewRepository != null) {
                Double avg = reviewRepository.findAverageRatingByTourId(tour.getId());
                if (avg != null) {
                    averageRating = Math.round(avg * 10.0) / 10.0;
                }
                
                Long count = reviewRepository.countByTourId(tour.getId());
                if (count != null) {
                    reviewCount = count;
                }
            }
            
            tourData.put("averageRating", averageRating);
            tourData.put("reviewCount", reviewCount);
            
            responseList.add(tourData);
        }
        
        return ResponseEntity.ok(responseList);
        
    } catch (Exception e) {
        System.err.println("❌ Ошибка при получении всех туров: " + e.getMessage());
        return ResponseEntity.status(500).body(null);
    }
}

    // ============================
    // 2️⃣ Получить тур по ID
    // ============================
   // ============================
// 2️⃣ Получить тур по ID с рейтингом
// ============================
@GetMapping("/{id}")
public ResponseEntity<?> getTour(@PathVariable Long id) {
    try {
        Optional<Tour> tourOpt = tourRepository.findById(id);
        if (tourOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Tour tour = tourOpt.get();
        
        // 🔥 ВЫЧИСЛЯЕМ СТАТИСТИКУ ОТЗЫВОВ
        Double averageRating = 0.0;
        Long reviewCount = 0L;
        
        if (reviewRepository != null) {
            // Получаем средний рейтинг
            Double avg = reviewRepository.findAverageRatingByTourId(id);
            if (avg != null) {
                averageRating = Math.round(avg * 10.0) / 10.0; // Округляем до 1 знака
            }
            
            // Получаем количество отзывов
            Long count = reviewRepository.countByTourId(id);
            if (count != null) {
                reviewCount = count;
            }
            
            System.out.println("📊 Для тура " + id + ": рейтинг=" + averageRating + 
                             ", отзывов=" + reviewCount);
        }
        
        // 🔥 СОЗДАЕМ ОТВЕТ С РЕЙТИНГОМ
        Map<String, Object> response = new HashMap<>();
        response.put("id", tour.getId());
        response.put("title", tour.getTitle());
        response.put("description", tour.getDescription());
        response.put("price", tour.getPrice());
        response.put("startDate", tour.getStartDate());
        response.put("endDate", tour.getEndDate());
        response.put("destination", tour.getDestination());
        response.put("guide", tour.getGuide());
        response.put("imageUrls", tour.getImageUrls());
        response.put("createdAt", tour.getCreatedAt());
        
        // 🔥 ДОБАВЛЯЕМ РЕЙТИНГ
        response.put("averageRating", averageRating);
        response.put("reviewCount", reviewCount);
        
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        System.err.println("❌ Ошибка при получении тура: " + e.getMessage());
        e.printStackTrace();
        return ResponseEntity.status(500).body("Ошибка сервера: " + e.getMessage());
    }
}
    // ============================
    // 4️⃣ Обновить тур
    // ============================
  // Обнови метод updateTour:
@PutMapping("/{id}")
public ResponseEntity<?> updateTour(@PathVariable Long id, 
                                   @RequestBody Tour updatedTour,
                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
    try {
        // Проверяем авторизацию
        User user = getUserFromAuthHeader(authHeader);
        if (user == null) {
            return ResponseEntity.status(401).body("Не авторизован");
        }
        
        // Проверяем что пользователь - гид
        if (!"GUIDE".equals(user.getRole())) {
            return ResponseEntity.status(403).body("Только гиды могут редактировать туры");
        }
        
        // Находим тур
        Optional<Tour> tourOpt = tourRepository.findById(id);
        if (tourOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Тур не найден");
        }
        
        Tour tour = tourOpt.get();
        
        // Проверяем что тур принадлежит этому гиду
        if (tour.getGuide() == null || !tour.getGuide().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Вы не можете редактировать этот тур");
        }
        
        // Обновляем поля
        tour.setTitle(updatedTour.getTitle());
        tour.setDescription(updatedTour.getDescription());
        tour.setPrice(updatedTour.getPrice());
        tour.setDestination(updatedTour.getDestination());
        tour.setStartDate(updatedTour.getStartDate());
        tour.setEndDate(updatedTour.getEndDate());
        
        Tour saved = tourRepository.save(tour);
        return ResponseEntity.ok(saved);
        
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
    }
}

  // Обнови метод deleteTour:
@DeleteMapping("/{id}")
public ResponseEntity<?> deleteTour(@PathVariable Long id,
                                   @RequestHeader(value = "Authorization", required = false) String authHeader) {
    try {
        User user = getUserFromAuthHeader(authHeader);
        if (user == null) {
            return ResponseEntity.status(401).body("Не авторизован");
        }
        
        if (!"GUIDE".equals(user.getRole())) {
            return ResponseEntity.status(403).body("Только гиды могут удалять туры");
        }
        
        Optional<Tour> tourOpt = tourRepository.findById(id);
        if (tourOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Тур не найден");
        }
        
        Tour tour = tourOpt.get();
        
        // Проверяем что тур принадлежит этому гиду
        if (tour.getGuide() == null || !tour.getGuide().getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(403).body("Вы не можете удалить этот тур");
        }
        
        tourRepository.deleteById(id);
        return ResponseEntity.ok("Тур удалён");
        
    } catch (Exception e) {
        return ResponseEntity.status(500).body("Ошибка: " + e.getMessage());
    }
}

// 🔥 Добавь этот метод в TourController (такой же как в BookingController):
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
    // ============================
    // 6️⃣ Загрузить фото
    // ============================
    @PostMapping("/{id}/upload")
    public ResponseEntity<Map<String, String>> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        Optional<Tour> opt = tourRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Tour tour = opt.get();

        String folder = "uploads/";
        Files.createDirectories(Paths.get(folder));

        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path path = Paths.get(folder + filename);

        Files.write(path, file.getBytes());

        String fileUrl = "/api/tours/image/" + filename;

        List<String> urls = tour.getImageUrls();
        if (urls == null) urls = new ArrayList<>();
        urls.add(fileUrl);

        tour.setImageUrls(urls);
        tourRepository.save(tour);

        Map<String, String> response = new HashMap<>();
        response.put("url", fileUrl);

        return ResponseEntity.ok(response);
    }

    // ============================
    // 7️⃣ Отдаём картинку клиенту
    // ============================
    @GetMapping("/image/{filename}")
    public ResponseEntity<byte[]> getImage(@PathVariable String filename) throws IOException {
        Path imgPath = Paths.get("uploads/" + filename);

        if (!Files.exists(imgPath)) return ResponseEntity.notFound().build();

        byte[] image = Files.readAllBytes(imgPath);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE)
                .body(image);
    }
    
    @DeleteMapping("/{id}/photos")
    public ResponseEntity<?> deleteAllPhotos(@PathVariable Long id) {
        Tour tour = tourRepository.findById(id).orElse(null);
        if (tour == null) return ResponseEntity.notFound().build();

        tour.getImageUrls().clear();
        tourRepository.save(tour);

        return ResponseEntity.ok().build();
    }
   
}