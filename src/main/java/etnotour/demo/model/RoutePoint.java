package etnotour.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class RoutePoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double latitude;
    private Double longitude;
    private String name;
    private String description;
    private Integer pointOrder; // порядок точки в маршруте
    private String type;        // start, checkpoint, finish

    // Связь с TourRoute (опционально, если нужна двусторонняя связь)
    @ManyToOne
    @JsonIgnore  // чтобы не было циклических ссылок при сериализации JSON
    private TourRoute tourRoute;

    public RoutePoint() {}

    public RoutePoint(Double latitude, Double longitude, String name) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.name = name;
        this.type = "checkpoint";
    }

    public RoutePoint(Double latitude, Double longitude, String name, Integer pointOrder) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.name = name;
        this.pointOrder = pointOrder;
        this.type = "checkpoint";
    }

    // --- Геттеры и сеттеры ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getPointOrder() { return pointOrder; }
    public void setPointOrder(Integer pointOrder) { this.pointOrder = pointOrder; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public TourRoute getTourRoute() { return tourRoute; }
    public void setTourRoute(TourRoute tourRoute) { this.tourRoute = tourRoute; }

    // Дополнительный полезный метод
    public String getFullInfo() {
        return String.format("%s (%.6f, %.6f) - %s", name, latitude, longitude, type);
    }

    // Метод для проверки является ли точка стартовой
    public boolean isStartPoint() {
        return "start".equalsIgnoreCase(type);
    }

    // Метод для проверки является ли точка конечной
    public boolean isFinishPoint() {
        return "finish".equalsIgnoreCase(type);
    }

    // Метод для проверки является ли точка контрольной
    public boolean isCheckpoint() {
        return "checkpoint".equalsIgnoreCase(type) || type == null;
    }
}