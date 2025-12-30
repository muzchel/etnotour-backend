package etnotour.demo.dto;

import lombok.Data;
import java.time.LocalDate; // ⚠️ LocalDate

@Data
public class ReviewDTO {
    private Long id;
    private Long userId;
    private Long tourId;
    private String username;
    private String userAvatar;
    private Integer rating;
    private String comment;
    private LocalDate createdAt; // ⚠️ LocalDate
    private Boolean isVerified;
    private String guideReply;
    private LocalDate guideReplyDate; // ⚠️ LocalDate
}