package etnotour.demo.service;

import etnotour.demo.dto.ReviewDTO;
import etnotour.demo.model.Review;
import etnotour.demo.model.Tour;
import etnotour.demo.model.User;
import etnotour.demo.repository.ReviewRepository;
import etnotour.demo.repository.TourRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate; // ⚠️ LocalDate
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final TourRepository tourRepository;
    
    public ReviewService(ReviewRepository reviewRepository, TourRepository tourRepository) {
        this.reviewRepository = reviewRepository;
        this.tourRepository = tourRepository;
    }
    
    public List<ReviewDTO> getReviewsByTourId(Long tourId) {
        return reviewRepository.findByTourId(tourId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<ReviewDTO> getReviewsByUserId(Long userId) {
        return reviewRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ReviewDTO createReview(ReviewDTO reviewDTO, User currentUser) {
        // Проверка существования тура
        Tour tour = tourRepository.findById(reviewDTO.getTourId())
                .orElseThrow(() -> new RuntimeException("Тур не найден"));
        
        // Проверка, что пользователь уже не оставлял отзыв
        if (hasUserReviewedTour(currentUser.getId(), tour.getId())) {
            throw new RuntimeException("Вы уже оставляли отзыв на этот тур");
        }
        
        // Создание отзыва
        Review review = new Review();
        review.setUser(currentUser);
        review.setTour(tour);
        review.setRating(reviewDTO.getRating());
        review.setComment(reviewDTO.getComment());
        review.setCreatedAt(LocalDate.now()); // ⚠️ LocalDate.now()
        review.setIsVerified(false);
        
        Review savedReview = reviewRepository.save(review);
        return convertToDTO(savedReview);
    }
    
    @Transactional
    public ReviewDTO addGuideReply(Long reviewId, String reply, User currentUser) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Отзыв не найден"));
        
        // Проверка, что текущий пользователь - гид этого тура
        if (review.getTour().getGuide() == null || 
            !review.getTour().getGuide().getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Вы не являетесь гидом этого тура");
        }
        
        review.setGuideReply(reply);
        review.setGuideReplyDate(LocalDate.now()); // ⚠️ LocalDate.now()
        
        Review updatedReview = reviewRepository.save(review);
        return convertToDTO(updatedReview);
    }
    
    @Transactional
    public void deleteReview(Long reviewId, User currentUser) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Отзыв не найден"));
        
        // Проверка прав: автор отзыва, гид тура или админ
        boolean isAuthor = review.getUser().getId().equals(currentUser.getId());
        boolean isTourGuide = review.getTour().getGuide() != null && 
                              review.getTour().getGuide().getUser().getId().equals(currentUser.getId());
        boolean isAdmin = "ADMIN".equals(currentUser.getRole());
        
        if (!isAuthor && !isTourGuide && !isAdmin) {
            throw new RuntimeException("Недостаточно прав для удаления отзыва");
        }
        
        reviewRepository.delete(review);
    }
    
    public Double getAverageRatingByTourId(Long tourId) {
        return reviewRepository.findAverageRatingByTourId(tourId);
    }
    
    public boolean hasUserReviewedTour(Long userId, Long tourId) {
        return reviewRepository.existsByUserIdAndTourId(userId, tourId);
    }
    
    private ReviewDTO convertToDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        dto.setId(review.getId());
        dto.setUserId(review.getUser().getId());
        dto.setTourId(review.getTour().getId());
        dto.setUsername(review.getUser().getUsername());
        dto.setUserAvatar(review.getUser().getAvatarUrl());
        dto.setRating(review.getRating());
        dto.setComment(review.getComment());
        dto.setCreatedAt(review.getCreatedAt()); // ⚠️ LocalDate
        dto.setIsVerified(review.getIsVerified());
        dto.setGuideReply(review.getGuideReply());
        dto.setGuideReplyDate(review.getGuideReplyDate()); // ⚠️ LocalDate
        return dto;
    }
}