package etnotour.demo.controller;

import etnotour.demo.model.User;
import etnotour.demo.repository.UserRepository;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;


import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // -------------------- РЕГИСТРАЦИЯ --------------------
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Пользователь с таким email уже существует");
        }
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
    user.setUsername(user.getEmail());
}

        userRepository.save(user);
        return ResponseEntity.ok("Регистрация успешна");
    }

    // -------------------- ВХОД --------------------
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody User loginData) {
    Optional<User> userOpt = userRepository.findByEmail(loginData.getEmail());

    if (userOpt.isEmpty()) {
        return ResponseEntity.status(404).body("Пользователь не найден");
    }

    User user = userOpt.get();

    if (!user.getPassword().equals(loginData.getPassword())) {
        return ResponseEntity.status(401).body("Неверный пароль");
    }

    // 🔥 Простой токен: user_id:timestamp
    String simpleToken = user.getId() + ":" + System.currentTimeMillis();
    String encodedToken = java.util.Base64.getEncoder().encodeToString(simpleToken.getBytes());
    
    // Возвращаем токен в заголовке
    return ResponseEntity.ok()
            .header("Authorization", "Bearer " + encodedToken)
            .body(user);
}

    // -------------------- ПОЛУЧЕНИЕ ДАННЫХ ПО ID --------------------
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isPresent()) {
            return ResponseEntity.ok(userOpt.get());
        } else {
            return ResponseEntity.status(404).body("Пользователь не найден");
        }
    }

    // -------------------- ПОЛУЧЕНИЕ ДАННЫХ ПО EMAIL --------------------
    @GetMapping("/byEmail")
    public ResponseEntity<?> getUserByEmail(@RequestParam String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            return ResponseEntity.ok(userOpt.get());
        } else {
            return ResponseEntity.status(404).body("Пользователь не найден");
        }
    }

    // -------------------- ОБНОВЛЕНИЕ ПАРОЛЯ --------------------
    @PutMapping("/updatePassword")
    public ResponseEntity<?> updatePassword(@RequestParam String email, @RequestParam String newPassword) {
        Optional<User> userOpt = userRepository.findByEmail(email);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(newPassword);
            userRepository.save(user);
            return ResponseEntity.ok("Пароль успешно обновлён");
        } else {
            return ResponseEntity.status(404).body("Пользователь не найден");
        }
    }
    @GetMapping("/all")
public List<User> getAllUsers() {
    return userRepository.findAll();
}

@DeleteMapping("/{id}")
public ResponseEntity<?> deleteUser(@PathVariable Long id) {
    if (!userRepository.existsById(id)) {
        return ResponseEntity.status(404).body("Пользователь не найден");
    }
    userRepository.deleteById(id);
    return ResponseEntity.noContent().build();
}

}
