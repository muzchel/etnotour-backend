package etnotour.demo.repository;

import etnotour.demo.model.Tour;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import etnotour.demo.model.Guide;
import java.util.List;

@Repository
public interface TourRepository extends JpaRepository<Tour, Long> {
    
    List<Tour> findByGuide(Guide guide);
    
    // 🔥 УДАЛИТЬ ЭТОТ МЕТОД (он использует несуществующее поле participantCount)
    // @Query("SELECT t FROM Tour t WHERE t.participantCount >= t.maxParticipants AND t.active = true")
    // List<Tour> findFullTours();
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    
    // Активные туры
    @Query("SELECT t FROM Tour t WHERE t.active = true")
    List<Tour> findActiveTours();
    
    // Неактивные туры
    @Query("SELECT t FROM Tour t WHERE t.active = false")
    List<Tour> findInactiveTours();
    
    // Количество активных туров
    @Query("SELECT COUNT(t) FROM Tour t WHERE t.active = true")
    Long countActiveTours();
    
    // Туры на модерации
    @Query("SELECT t FROM Tour t WHERE t.active = false ORDER BY t.createdAt DESC")
    List<Tour> findPendingTours();
    
    // Туры с гидами
    @Query("SELECT t FROM Tour t JOIN FETCH t.guide g JOIN FETCH g.user ORDER BY t.createdAt DESC")
    List<Tour> findAllWithGuide();
    
    // Поиск туров по названию или описанию
    @Query("SELECT t FROM Tour t WHERE " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(t.destination) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Tour> searchTours(@Param("query") String query);
    
    // Туры по категории (если есть поле category)
    // @Query("SELECT t FROM Tour t WHERE t.category = :category AND t.active = true")
    // List<Tour> findByCategory(@Param("category") String category);
    
    // Предстоящие туры (если startDate в формате, который можно сравнивать)
    // @Query("SELECT t FROM Tour t WHERE t.startDate > CURRENT_DATE AND t.active = true ORDER BY t.startDate ASC")
    // List<Tour> findUpcomingTours();
    
    // Завершенные туры
    // @Query("SELECT t FROM Tour t WHERE t.endDate < CURRENT_DATE ORDER BY t.endDate DESC")
    // List<Tour> findCompletedTours();
    
    // Статистика по турам (упрощенная версия)
    @Query(value = "SELECT t.destination, COUNT(*) as tour_count " +
           "FROM tours t " +
           "WHERE t.is_active = true " +
           "GROUP BY t.destination", nativeQuery = true)
    List<Object[]> getTourStatistics();
}