package etnotour.demo.model;

import jakarta.persistence.*;  // 🔥 ДЛЯ Spring Boot 3.x используйте jakarta.persistence
import java.util.Date;

@Entity
@Table(name = "notifications")
public class Notification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender; // null для системных уведомлений
    
    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private User receiver;
    
    private String title;
    
    @Column(length = 1000)
    private String message;
    
    private String type; // "guide_message", "system", "tour_reminder", "booking", "payment"
    
    @Column(name = "related_tour_id")
    private Long relatedTourId;
    
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;
    
    @Column(name = "is_read")
    private boolean isRead;
    
    // Конструкторы
    public Notification() {
        this.createdAt = new Date();
        this.isRead = false;
    }
    
    public Notification(String title, String message, String type) {
        this();
        this.title = title;
        this.message = message;
        this.type = type;
    }
    
    public Notification(User sender, User receiver, String title, String message, String type, Long relatedTourId) {
        this();
        this.sender = sender;
        this.receiver = receiver;
        this.title = title;
        this.message = message;
        this.type = type;
        this.relatedTourId = relatedTourId;
    }
    
    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }
    
    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public Long getRelatedTourId() { return relatedTourId; }
    public void setRelatedTourId(Long relatedTourId) { this.relatedTourId = relatedTourId; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}