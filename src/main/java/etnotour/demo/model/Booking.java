package etnotour.demo.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"bookings"})
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "tour_id", nullable = false)
    @JsonIgnoreProperties({"bookings"})
    private Tour tour;

    @Column(name = "booked_at")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bookedAt = LocalDate.now();

    private String status;
    private String note;
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    @Column(name = "payment_status")
    private String paymentStatus = "PENDING"; // PENDING, PAID, FAILED, REFUNDED
    
    @Column(name = "payment_method")
    private String paymentMethod; // CARD, CASH, TRANSFER
    
    @Column(name = "transaction_id")
    private String transactionId;
    
    @Column(name = "amount_paid")
    private Double amountPaid;
    
    @Transient
    private Long tourId;
    
    @Transient
    private Long userId;

    public Booking() {
        this.bookedAt = LocalDate.now();
        this.paymentStatus = "PENDING";
    }

    // Геттеры и сеттеры для транзиентных полей
    public Long getTourId() {
        if (tour != null) {
            return tour.getId();
        }
        return tourId;
    }
    
    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }
    
    public Long getUserId() {
        if (user != null) {
            return user.getId();
        }
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { this.tour = tour; }

    public LocalDate getBookedAt() { return bookedAt; }
    public void setBookedAt(LocalDate bookedAt) { this.bookedAt = bookedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    
    // 🔥 ДОБАВЛЕНО
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public Double getAmountPaid() { 
        if (amountPaid == null && tour != null) {
            return tour.getPrice();
        }
        return amountPaid; 
    }
    public void setAmountPaid(Double amountPaid) { this.amountPaid = amountPaid; }
    
    // 🔥 Метод для подсчета доходов
    public boolean isPaid() {
        return "PAID".equalsIgnoreCase(paymentStatus);
    }
}