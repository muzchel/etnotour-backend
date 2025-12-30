package etnotour.demo.controller;

import etnotour.demo.dto.GuideResponse;
import etnotour.demo.model.*;
import etnotour.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/guides")
@CrossOrigin(origins = "*")
public class GuideController {

    @Autowired
    private GuideRepository guideRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TourRepository tourRepository;

    // -------------------- СТАТУС СТАНОВЛЕНИЯ ГИДОМ --------------------
    @PostMapping("/register/{userId}")
    public ResponseEntity<?> registerAsGuide(@PathVariable Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Пользователь не найден");
        }
        
        User user = userOpt.get();
        
        // Проверяем, не является ли уже гидом
        if (guideRepository.existsByUserId(userId)) {
            return ResponseEntity.badRequest().body("Пользователь уже является гидом");
        }
        
        // Меняем роль
        user.setRole("GUIDE");
        userRepository.save(user);
        
        // Создаем запись гида
        Guide guide = new Guide(user);
        guideRepository.save(guide);
        
        return ResponseEntity.ok("Вы успешно стали гидом!");
    }

    // -------------------- ПОЛУЧЕНИЕ ГИДА ПО ID ПОЛЬЗОВАТЕЛЯ --------------------
    @GetMapping("/by-user/{userId}")
    public ResponseEntity<?> getGuideByUserId(@PathVariable Long userId) {
        Optional<Guide> guideOpt = guideRepository.findByUserId(userId);
        if (guideOpt.isPresent()) {
            Guide guide = guideOpt.get();
            User user = guide.getUser();
            
            // Создаем DTO для ответа
            GuideResponse response = new GuideResponse(
                guide.getId(),
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                guide.getLicenseNumber(),
                guide.getExperience(),
                guide.getRating()
            );
            
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(404).body("Гид не найден");
    }

    // -------------------- ТУРЫ ГИДА --------------------
    @GetMapping("/{guideId}/tours")
    public ResponseEntity<?> getGuideTours(@PathVariable Long guideId) {
        Optional<Guide> guideOpt = guideRepository.findById(guideId);
        if (guideOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Гид не найден");
        }
        
        Guide guide = guideOpt.get();
        List<Tour> tours = tourRepository.findByGuide(guide);
        return ResponseEntity.ok(tours);
    }

    // -------------------- ОБНОВЛЕНИЕ ИНФОРМАЦИИ ГИДА --------------------
    @PutMapping("/{guideId}")
    public ResponseEntity<?> updateGuideInfo(@PathVariable Long guideId, @RequestBody Guide updatedGuide) {
        Optional<Guide> guideOpt = guideRepository.findById(guideId);
        if (guideOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Гид не найден");
        }
        
        Guide guide = guideOpt.get();
        if (updatedGuide.getLicenseNumber() != null) {
            guide.setLicenseNumber(updatedGuide.getLicenseNumber());
        }
        if (updatedGuide.getExperience() != null) {
            guide.setExperience(updatedGuide.getExperience());
        }
        
        guideRepository.save(guide);
        return ResponseEntity.ok("Информация гида обновлена");
    }
}