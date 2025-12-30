package etnotour.demo.dto;

import etnotour.demo.model.Tour; // ДОБАВЬТЕ ЭТОТ ИМПОРТ
import lombok.Data;

@Data
public class TourWithRatingDTO {
    private Tour tour;
    private Double averageRating;
    private Long reviewCount;
    
    public TourWithRatingDTO(Tour tour, Double averageRating, Long reviewCount) {
        this.tour = tour;
        this.averageRating = averageRating;
        this.reviewCount = reviewCount;
    }
    }