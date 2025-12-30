package etnotour.demo.dto;

public class RoutePointDTO {
    private Double latitude;
    private Double longitude;
    private String name;
    private String description;
    private Integer pointOrder;
    private String type;

    // --- Геттеры и сеттеры ---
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
}
