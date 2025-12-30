package etnotour.demo.repository;

import etnotour.demo.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.tour WHERE b.user.id = :userId")
    List<Booking> findByUserIdWithDetails(@Param("userId") Long userId);
    
    @Query("SELECT DISTINCT b.user.id FROM Booking b WHERE b.tour.id = :tourId")
    List<Long> findUserIdsByTourId(@Param("tourId") Long tourId);
    
    @Query("SELECT b FROM Booking b JOIN FETCH b.tour t WHERE b.user.id = :userId")
    List<Booking> findByUserId(@Param("userId") Long userId);
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    
    // Количество бронирований по статусу
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status")
    Long countByStatus(@Param("status") String status);
    
    // Количество завершенных бронирований
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'завершено'")
    Long countCompletedBookings();
    
    // Общий доход (сумма оплаченных бронирований)
    @Query("SELECT COALESCE(SUM(b.amountPaid), 0) FROM Booking b WHERE b.paymentStatus = 'PAID'")
    Double calculateTotalRevenue();
    
    // ДОХОД ЗА ПЕРИОД (ИСПРАВЛЕННЫЙ МЕТОД - без использования NOW())
    @Query("SELECT COALESCE(SUM(b.amountPaid), 0) FROM Booking b " +
           "WHERE b.paymentStatus = 'PAID' AND b.bookedAt >= :startDate AND b.bookedAt <= :endDate")
    Double calculateRevenueByPeriod(@Param("startDate") String startDate, 
                                   @Param("endDate") String endDate);
    
    // Бронирования с платежами
    @Query("SELECT b FROM Booking b WHERE b.paymentStatus IS NOT NULL ORDER BY b.bookedAt DESC")
    List<Booking> findBookingsWithPayments();
    
    // Неоплаченные бронирования
    @Query("SELECT b FROM Booking b WHERE b.paymentStatus != 'PAID' OR b.paymentStatus IS NULL")
    List<Booking> findUnpaidBookings();
    
    // Бронирования по туру с деталями
    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.tour WHERE b.tour.id = :tourId")
    List<Booking> findByTourIdWithDetails(@Param("tourId") Long tourId);
    
    // Статистика бронирований по месяцам (ИСПРАВЛЕННЫЙ ЗАПРОС)
    @Query(value = "SELECT EXTRACT(YEAR FROM b.booked_at) as year, " +
           "EXTRACT(MONTH FROM b.booked_at) as month, " +
           "COUNT(*) as count, " +
           "COALESCE(SUM(b.amount_paid), 0) as revenue " +
           "FROM bookings b " +
           "WHERE b.payment_status = 'PAID' " +
           "GROUP BY EXTRACT(YEAR FROM b.booked_at), EXTRACT(MONTH FROM b.booked_at) " +
           "ORDER BY year DESC, month DESC", nativeQuery = true)
    List<Object[]> getMonthlyBookingStats();
}