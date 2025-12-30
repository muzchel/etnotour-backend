package etnotour.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "reviews")
public class Review {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne
    @JoinColumn(name = "tour_id", nullable = false)
    private Tour tour;
    
    @Column(nullable = false)
    private Integer rating;
    
    @Column(columnDefinition = "TEXT")
    private String comment;
    
    @Column(name = "created_at")
    private LocalDate createdAt = LocalDate.now();
    
    @Column(name = "is_verified")
    private Boolean isVerified = false;
    
    @Column(name = "guide_reply", columnDefinition = "TEXT")
    private String guideReply;
    
    @Column(name = "guide_reply_date")
    private LocalDate guideReplyDate;
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    @Column(name = "is_visible", nullable = false)
    private boolean visible = true; // Видимость отзыва (модерация)
    
    // 🔥 ДОБАВЛЕНО: Транзиентные поля для удобства
    @Transient
    private String username;
    
    @Transient
    private String tourTitle;

    public Review() {}
    
    public Review(User user, Tour tour, Integer rating, String comment) {
        this.user = user;
        this.tour = tour;
        this.rating = rating;
        this.comment = comment;
        this.visible = true;
    }
    
    // 🔥 ДОБАВЛЕНО: Метод для инициализации транзиентных полей
    @PostLoad
    private void initTransientFields() {
        if (user != null) {
            this.username = user.getUsername();
        }
        if (tour != null) {
            this.tourTitle = tour.getTitle();
        }
    }
    
    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getUser() { return user; }
    public void setUser(User user) { 
        this.user = user;
        if (user != null) {
            this.username = user.getUsername();
        }
    }
    
    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { 
        this.tour = tour;
        if (tour != null) {
            this.tourTitle = tour.getTitle();
        }
    }
    
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { 
        if (rating < 1) rating = 1;
        if (rating > 5) rating = 5;
        this.rating = rating; 
    }
    
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    
    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }
    
    public Boolean getIsVerified() { return isVerified; }
    public void setIsVerified(Boolean isVerified) { this.isVerified = isVerified; }
    
    public String getGuideReply() { return guideReply; }
    public void setGuideReply(String guideReply) { 
        this.guideReply = guideReply;
        this.guideReplyDate = LocalDate.now();
    }
    
    public LocalDate getGuideReplyDate() { return guideReplyDate; }
    public void setGuideReplyDate(LocalDate guideReplyDate) { this.guideReplyDate = guideReplyDate; }
    
    // 🔥 ДОБАВЛЕНО
    public boolean isVisible() { return visible; }
    public boolean getVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
    
    // 🔥 ДОБАВЛЕНО: Геттеры для транзиентных полей
    public String getUsername() { 
        if (username == null && user != null) {
            username = user.getUsername();
        }
        return username;
    }
    
    public String getTourTitle() { 
        if (tourTitle == null && tour != null) {
            tourTitle = tour.getTitle();
        }
        return tourTitle;
    }
    
    // 🔥 Метод для админки
    public void toggleVisibility() {
        this.visible = !this.visible;
    }
}