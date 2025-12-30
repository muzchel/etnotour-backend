package etnotour.demo.dto;

import java.util.List;

public class TourRouteDTO {
    private Long tourId;
    private Double totalDistance;
    private Integer estimatedTime;
    private String polyline;
    private List<RoutePointDTO> points;

    // --- Геттеры и сеттеры ---
    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }

    public Double getTotalDistance() { return totalDistance; }
    public void setTotalDistance(Double totalDistance) { this.totalDistance = totalDistance; }

    public Integer getEstimatedTime() { return estimatedTime; }
    public void setEstimatedTime(Integer estimatedTime) { this.estimatedTime = estimatedTime; }

    public String getPolyline() { return polyline; }
    public void setPolyline(String polyline) { this.polyline = polyline; }

    public List<RoutePointDTO> getPoints() { return points; }
    public void setPoints(List<RoutePointDTO> points) { this.points = points; }
}
