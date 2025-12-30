package etnotour.demo.repository;

import etnotour.demo.model.Guide;
import etnotour.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GuideRepository extends JpaRepository<Guide, Long> {
    
    Optional<Guide> findByUser(User user);
    Optional<Guide> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    
    // Все гиды с пользователями
    @Query("SELECT g FROM Guide g JOIN FETCH g.user ORDER BY g.rating DESC")
    List<Guide> findAllWithUser();
    
    // Гид с максимальным рейтингом
    @Query("SELECT g FROM Guide g ORDER BY g.rating DESC")
    List<Guide> findTopRatedGuides();
    
    // Гид с минимальным рейтингом
    @Query("SELECT g FROM Guide g ORDER BY g.rating ASC")
    List<Guide> findLowestRatedGuides();
    
    // Гид по опыту
    @Query("SELECT g FROM Guide g WHERE g.experience LIKE %:experience%")
    List<Guide> findByExperienceContaining(@Param("experience") String experience);
    
    // Статистика по гидам
    @Query(value = "SELECT g.id, u.full_name, g.rating, g.experience, " +
           "COUNT(DISTINCT t.id) as tour_count, " +
           "COUNT(DISTINCT b.id) as booking_count " +
           "FROM guides g " +
           "JOIN users u ON g.user_id = u.id " +
           "LEFT JOIN tours t ON g.id = t.guide_id " +
           "LEFT JOIN bookings b ON t.id = b.tour_id " +
           "GROUP BY g.id, u.full_name, g.rating, g.experience", nativeQuery = true)
    List<Object[]> getGuideStatistics();
    
    // Гид с активными турами
    @Query("SELECT g FROM Guide g WHERE EXISTS (" +
           "SELECT t FROM Tour t WHERE t.guide.id = g.id AND t.active = true)")
    List<Guide> findGuidesWithActiveTours();
}