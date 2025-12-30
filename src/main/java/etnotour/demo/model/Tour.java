package etnotour.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tours")
public class Tour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    private String description;
    private Double price;
    private String destination;
    private String startDate;
    private String endDate;
    
    @ElementCollection
    @CollectionTable(name = "tour_images", joinColumns = @JoinColumn(name = "tour_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();
    
    @ManyToOne
    @JoinColumn(name = "guide_id")
    private Guide guide;
    
    // 🔥 ДОБАВЛЕНО ДЛЯ АДМИНКИ
    @Column(name = "is_active", nullable = false)
    private boolean active = true; // Статус тура
    
    @Transient
    private Double averageRating = 0.0;
    
    @Transient
    private Long reviewCount = 0L;
    
    @Transient
    private Integer participantCount = 0;
    
    @OneToMany(mappedBy = "tour", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Review> reviews;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    // 🔥 ДОБАВЛЕНО: Категория тура
    @Column(name = "category")
    private String category; // hiking, cultural, adventure, etc.
    
    // 🔥 ДОБАВЛЕНО: Максимальное количество участников
    @Column(name = "max_participants")
    private Integer maxParticipants;

    public Tour() {
        this.active = true;
        this.imageUrls = new ArrayList<>();
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    
    public List<String> getImageUrls() { 
        if (imageUrls == null) imageUrls = new ArrayList<>();
        return imageUrls; 
    }
    public void setImageUrls(List<String> imageUrls) { 
        if (imageUrls == null) imageUrls = new ArrayList<>();
        this.imageUrls = imageUrls; 
    }
    
    public Guide getGuide() { return guide; }
    public void setGuide(Guide guide) { this.guide = guide; }
    
    // 🔥 ДОБАВЛЕНО
    public boolean isActive() { return active; }
    public boolean getActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    
    public Double getAverageRating() { 
        if (averageRating == null) averageRating = 0.0;
        return averageRating; 
    }
    public void setAverageRating(Double averageRating) { this.averageRating = averageRating; }
    
    public Long getReviewCount() { 
        if (reviewCount == null) reviewCount = 0L;
        return reviewCount; 
    }
    public void setReviewCount(Long reviewCount) { this.reviewCount = reviewCount; }
    
    public Integer getParticipantCount() { 
        if (participantCount == null) participantCount = 0;
        return participantCount; 
    }
    public void setParticipantCount(Integer participantCount) { this.participantCount = participantCount; }
    
    public List<Review> getReviews() { 
        if (reviews == null) reviews = new ArrayList<>();
        return reviews; 
    }
    public void setReviews(List<Review> reviews) { 
        if (reviews == null) reviews = new ArrayList<>();
        this.reviews = reviews; 
    }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    // 🔥 ДОБАВЛЕНО
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public Integer getMaxParticipants() { 
        if (maxParticipants == null) maxParticipants = 20; // значение по умолчанию
        return maxParticipants; 
    }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }
    
    // 🔥 Методы для админки
    public void toggleStatus() {
        this.active = !this.active;
    }
    
    // 🔥 Метод для добавления фото
    public void addImageUrl(String imageUrl) {
        if (this.imageUrls == null) {
            this.imageUrls = new ArrayList<>();
        }
        this.imageUrls.add(imageUrl);
    }
}