package etnotour.demo.repository;

import etnotour.demo.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    List<Review> findByTourId(Long tourId);
    List<Review> findByUserId(Long userId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.tour.id = :tourId")
    Double findAverageRatingByTourId(@Param("tourId") Long tourId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.tour.id = :tourId")
    Long countByTourId(@Param("tourId") Long tourId);
    
    @Query("SELECT COUNT(r) > 0 FROM Review r WHERE r.user.id = :userId AND r.tour.id = :tourId")
    boolean existsByUserIdAndTourId(@Param("userId") Long userId, @Param("tourId") Long tourId);
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    
    // Средний рейтинг по всем отзывам
    @Query("SELECT AVG(r.rating) FROM Review r")
    Double findAverageRating();
    
    // Отзывы на модерации (не верифицированные)
    @Query("SELECT r FROM Review r WHERE r.isVerified = false ORDER BY r.createdAt DESC")
    List<Review> findPendingReviews();
    
    // Количество отзывов на модерации
    @Query("SELECT COUNT(r) FROM Review r WHERE r.isVerified = false")
    Long countPendingReviews();
    
    // Отзывы по видимости
    @Query("SELECT r FROM Review r WHERE r.visible = :visible ORDER BY r.createdAt DESC")
    List<Review> findByVisible(@Param("visible") boolean visible);
    
    // Отзывы с низким рейтингом (для мониторинга)
    @Query("SELECT r FROM Review r WHERE r.rating <= 2 ORDER BY r.createdAt DESC")
    List<Review> findLowRatingReviews();
    
    // Отзывы без ответа гида
    @Query("SELECT r FROM Review r WHERE r.guideReply IS NULL OR r.guideReply = ''")
    List<Review> findReviewsWithoutReply();
    
    // Статистика по отзывам (для дашборда)
    @Query("SELECT r.tour.id, COUNT(r), AVG(r.rating) " +
           "FROM Review r " +
           "GROUP BY r.tour.id")
    List<Object[]> getReviewStatistics();
    
    // Последние отзывы
    @Query("SELECT r FROM Review r ORDER BY r.createdAt DESC")
    List<Review> findRecentReviews();
    
    // Поиск отзывов по тексту
    @Query("SELECT r FROM Review r WHERE LOWER(r.comment) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(r.guideReply) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Review> searchByText(@Param("query") String query);
}