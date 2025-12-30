package etnotour.demo.model;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class TourRoute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long tourId;

    // ИСПРАВЛЕНО: orphanRemoval = true с правильной инициализацией
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoutePoint> points = new ArrayList<>();

    private Double totalDistance;
    private Integer estimatedTime;
    private String polyline;

    // --- Конструкторы ---
    public TourRoute() {
        this.points = new ArrayList<>();
    }

    public TourRoute(Long tourId) {
        this.tourId = tourId;
        this.points = new ArrayList<>();
    }

    // --- Геттеры и сеттеры ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public List<RoutePoint> getPoints() {
        if (points == null) {
            points = new ArrayList<>();
        }
        return points;
    }

    // ИСПРАВЛЕНО: Правильный сеттер для коллекции
    public void setPoints(List<RoutePoint> newPoints) {
        if (this.points == null) {
            this.points = new ArrayList<>();
        }
        this.points.clear(); // Очищаем старые точки
        if (newPoints != null) {
            this.points.addAll(newPoints); // Добавляем новые
        }
    }

    // Дополнительный метод для безопасного добавления точки
    public void addPoint(RoutePoint point) {
        if (this.points == null) {
            this.points = new ArrayList<>();
        }
        this.points.add(point);
    }

    public Double getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(Double totalDistance) {
        this.totalDistance = totalDistance;
    }

    public Integer getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(Integer estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public String getPolyline() {
        return polyline;
    }

    public void setPolyline(String polyline) {
        this.polyline = polyline;
    }

    // Метод для очистки всех точек
    public void clearPoints() {
        if (this.points != null) {
            this.points.clear();
        }
    }
}