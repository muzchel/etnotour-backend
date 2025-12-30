package etnotour.demo.repository;

import etnotour.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    
    // Поиск по имени пользователя
    Optional<User> findByUsername(String username);
    
    // Активные пользователи
    @Query("SELECT u FROM User u WHERE u.active = true")
    List<User> findActiveUsers();
    
    // Неактивные/заблокированные пользователи
    @Query("SELECT u FROM User u WHERE u.active = false")
    List<User> findInactiveUsers();
    
    // Количество активных пользователей
    @Query("SELECT COUNT(u) FROM User u WHERE u.active = true")
    Long countActiveUsers();
    
    // Пользователи по роли
    @Query("SELECT u FROM User u WHERE u.role = :role")
    List<User> findByRole(@Param("role") String role);
    
    // Активные пользователи по роли
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = true")
    List<User> findActiveByRole(@Param("role") String role);
    
    // Пользователи по статусу активности
    List<User> findByActive(boolean active);
    
    // Поиск пользователей
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(u.phone) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<User> searchUsers(@Param("query") String query);
    
    // Статистика регистраций (ИСПРАВЛЕННЫЙ ЗАПРОС ДЛЯ PostgreSQL)
    @Query(value = "SELECT DATE(u.created_at) as date, COUNT(*) as count " +
           "FROM users u " +
           "WHERE u.created_at >= (CURRENT_DATE - INTERVAL '30 days') " +
           "GROUP BY DATE(u.created_at) " +
           "ORDER BY date DESC", nativeQuery = true)
    List<Object[]> getRegistrationStats();
    
    // Пользователи с гидами
    @Query("SELECT u FROM User u WHERE u.guide IS NOT NULL")
    List<User> findUsersWithGuideProfile();
    
    // Последние зарегистрированные пользователи
    @Query("SELECT u FROM User u ORDER BY u.createdAt DESC")
    List<User> findRecentUsers();
    
    // Пользователи без заказов
    @Query("SELECT u FROM User u WHERE NOT EXISTS (" +
           "SELECT b FROM Booking b WHERE b.user.id = u.id)")
    List<User> findUsersWithoutBookings();
}